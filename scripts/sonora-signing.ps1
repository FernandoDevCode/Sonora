# PowerShell 7 on Windows. Keep both keystores outside the checkout.
[CmdletBinding()]
param(
    [ValidateSet('Check','Sign','Backup')]
    [string]$Action = 'Check',
    [string]$Destination
)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
Add-Type -AssemblyName System.Security
$root = Split-Path -Parent $PSScriptRoot
$folder = Join-Path $env:LOCALAPPDATA 'Sonora\Signing'
$store = Join-Path $folder 'sonora-release.p12'
$seal = Join-Path $folder 'sonora-release.dpapi'
$expected = '5156FA52CF815E9B57D2C427A7ED9E8E992702459DD1B563F723968491257578'
$package = 'io.github.fernandodevcode.sonora'

function Confirm-SonoraKey([string]$Path, [string]$Password) {
    $cert = [System.Security.Cryptography.X509Certificates.X509Certificate2]::new(
        $Path, $Password, [System.Security.Cryptography.X509Certificates.X509KeyStorageFlags]::EphemeralKeySet
    )
    try {
        $fingerprint = $cert.GetCertHashString([System.Security.Cryptography.HashAlgorithmName]::SHA256)
        if (!$cert.HasPrivateKey -or $fingerprint -ne $expected) { throw 'Unexpected Sonora signing identity' }
    } finally {
        $cert.Dispose()
    }
}

if (!(Test-Path -LiteralPath $store) -or !(Test-Path -LiteralPath $seal)) {
    throw 'Recover the original Sonora signing identity. Do not generate a replacement.'
}
$raw = [System.Security.Cryptography.ProtectedData]::Unprotect([IO.File]::ReadAllBytes($seal), $null, 'CurrentUser')
try {
    $pass = [Convert]::ToBase64String($raw)
    Confirm-SonoraKey $store $pass
    Write-Output "Sonora SHA-256 $expected"
    if ($Action -eq 'Check') { return }

    $jdk = Join-Path $root 'build\b1\jdk-25.0.5.1+2\bin'
    if (!(Test-Path -LiteralPath $jdk)) { $jdk = Join-Path $env:JAVA_HOME 'bin' }
    if ($Action -eq 'Backup') {
        if (!$Destination -or ![IO.Path]::IsPathFullyQualified($Destination)) { throw 'Use an absolute path outside Git.' }
        $output = [IO.Path]::GetFullPath($Destination)
        if (!$output.EndsWith('.p12', [StringComparison]::OrdinalIgnoreCase) -or
            $output.StartsWith("$root\", [StringComparison]::OrdinalIgnoreCase) -or
            (Test-Path -LiteralPath $output)) { throw 'Choose a new .p12 file outside the checkout.' }
        $first = Read-Host 'Senha da copia (16+ caracteres)' -AsSecureString
        $second = Read-Host 'Repita a senha' -AsSecureString
        try {
            $backupPass = [Net.NetworkCredential]::new('', $first).Password
            if ($first.Length -lt 16 -or $backupPass -cne [Net.NetworkCredential]::new('', $second).Password) {
                throw 'Passwords must match and contain at least 16 characters.'
            }
            $env:SONORA_SOURCE_PASS = $pass
            $env:SONORA_BACKUP_PASS = $backupPass
            $options = @(
                '-importkeystore', '-srckeystore', $store, '-srcstoretype', 'PKCS12', '-srcalias', 'sonora',
                '-srcstorepass:env', 'SONORA_SOURCE_PASS', '-destkeystore', $output, '-deststoretype', 'PKCS12',
                '-deststorepass:env', 'SONORA_BACKUP_PASS', '-destkeypass:env', 'SONORA_BACKUP_PASS', '-noprompt'
            )
            & "$jdk\keytool.exe" @options
            if ($LASTEXITCODE -ne 0) { throw 'Backup failed.' }
            Confirm-SonoraKey $output $backupPass
            Write-Output 'Backup verified. Store the password separately.'
        } finally {
            $first.Dispose()
            $second.Dispose()
            $backupPass = $null
            $env:SONORA_BACKUP_PASS = $null
        }
        return
    }

    $sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    $tools = Join-Path $sdk 'build-tools\36.0.0'
    $signer = Join-Path $tools 'lib\apksigner.jar'
    $apk = Join-Path $root 'androidApp\build\outputs\apk\standard\release\androidApp-standard-release-unsigned.apk'
    $badging = & "$tools\aapt2.exe" dump badging $apk
    if ($LASTEXITCODE -ne 0 -or !($badging -like "package: name='$package' *")) { throw 'Wrong package.' }
    $hash = (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash
    $output = Join-Path $root "build\Sonora-$($hash.Substring(0,12))-signed.apk"
    if (Test-Path -LiteralPath $output) { throw 'Signed output already exists.' }
    $env:SONORA_SOURCE_PASS = $pass
    $options = @(
        'sign', '--ks', $store, '--ks-key-alias', 'sonora', '--ks-pass', 'env:SONORA_SOURCE_PASS',
        '--v4-signing-enabled', 'false', '--out', $output, $apk
    )
    & "$jdk\java.exe" -jar $signer @options
    if ($LASTEXITCODE -ne 0) { throw 'APK signing failed.' }
    $env:SONORA_SOURCE_PASS = $null
    $verification = & "$jdk\java.exe" -jar $signer verify --verbose --print-certs $output
    if ($LASTEXITCODE -ne 0 -or !($verification -contains "Signer #1 certificate SHA-256 digest: $expected")) {
        throw 'Invalid signature or unexpected signing certificate.'
    }
    Write-Output $output
    Write-Output (Get-FileHash -LiteralPath $output -Algorithm SHA256).Hash
} finally {
    $env:SONORA_SOURCE_PASS = $null
    [Array]::Clear($raw, 0, $raw.Length)
    $pass = $null
}
