package com.metrolist.shared.youtube.playback

import com.metrolist.innertubex.cipher.PlayerConfigRepository

// Use the bundled InnerTubeX configuration only, even after importing older preferences.
object MetrolistPlayerConfigRepository : PlayerConfigRepository {
    override val enabled: Boolean = false
    override val sourceUrl: String = ""
    override val defaultSourceUrl: String = ""

    override var cachedJson: String
        get() = ""
        set(_) {}

    override var cachedAtMs: Long
        get() = 0L
        set(_) {}

    override var cachedSourceUrl: String
        get() = ""
        set(_) {}

    override var cachedEtag: String
        get() = ""
        set(_) {}
}
