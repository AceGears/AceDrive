package com.acegears.acedrive.core.domain.apps

/**
 * Maps discovered [AppSignals] to a category and integration level.
 * Parked-only categories are checked first so an app is never under-restricted
 * just because it also offers audio or location features.
 */
object AppClassifier {

    /** Video apps that do not declare a category to Android. */
    private val knownVideoPackages = setOf(
        "com.google.android.youtube",
        "com.netflix.mediaclient",
        "com.disney.disneyplus",
        "com.amazon.avod.thirdpartyclient",
        "com.plexapp.android",
        "org.jellyfin.mobile",
        "org.videolan.vlc",
    )

    fun classify(signals: AppSignals): AppEntry {
        val category = categoryOf(signals)
        val integration = when {
            category == AppCategory.NAVIGATION &&
                (signals.handlesGoogleNavigation || signals.handlesGeo) -> IntegrationLevel.NAVIGATION_INTENT
            category == AppCategory.AUDIO && signals.hasMediaBrowserService -> IntegrationLevel.MEDIA_BROWSER
            else -> IntegrationLevel.LAUNCH_ONLY
        }
        return AppEntry(signals.packageName, signals.label, category, integration)
    }

    private fun categoryOf(s: AppSignals): AppCategory = when {
        s.platformCategory == PlatformCategory.VIDEO || s.packageName in knownVideoPackages -> AppCategory.VIDEO
        s.platformCategory == PlatformCategory.GAME -> AppCategory.GAME
        s.isBrowser -> AppCategory.BROWSER
        s.platformCategory == PlatformCategory.MAPS || s.handlesGoogleNavigation -> AppCategory.NAVIGATION
        s.platformCategory == PlatformCategory.AUDIO || s.hasMediaBrowserService -> AppCategory.AUDIO
        s.platformCategory == PlatformCategory.SOCIAL -> AppCategory.COMMUNICATION
        s.platformCategory == PlatformCategory.PRODUCTIVITY -> AppCategory.PRODUCTIVITY
        else -> AppCategory.OTHER
    }
}
