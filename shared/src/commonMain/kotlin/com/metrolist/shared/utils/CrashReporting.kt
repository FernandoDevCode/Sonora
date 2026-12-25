package com.metrolist.shared.utils

// Restoring a backup must never reactivate the upstream crash collector.
fun isCrashReportingAvailable(): Boolean = false
