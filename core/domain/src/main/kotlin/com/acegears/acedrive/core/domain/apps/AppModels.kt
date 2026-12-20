package com.acegears.acedrive.core.domain.apps

enum class AppCategory { NAVIGATION, AUDIO, COMMUNICATION, VIDEO, GAME, BROWSER, PRODUCTIVITY, OTHER }

/** How deeply AceDrive can work with an app. Shown to the user so launch-only apps are never oversold. */
enum class IntegrationLevel {
    /** Exposes a media browser service: playback can be browsed and controlled. */
    MEDIA_BROWSER,

    /** Accepts navigation intents: a destination can be handed over. */
    NAVIGATION_INTENT,

    /** Can only be opened. */
    LAUNCH_ONLY,
}

/** The category an app declares to Android, if any. */
enum class PlatformCategory { GAME, AUDIO, VIDEO, IMAGE, SOCIAL, NEWS, MAPS, PRODUCTIVITY, UNDEFINED }

/** Raw facts discovered about an installed app. */
data class AppSignals(
    val packageName: String,
    val label: String,
    val platformCategory: PlatformCategory = PlatformCategory.UNDEFINED,
    val hasMediaBrowserService: Boolean = false,
    val handlesGoogleNavigation: Boolean = false,
    val handlesGeo: Boolean = false,
    val isBrowser: Boolean = false,
)

data class AppEntry(
    val packageName: String,
    val label: String,
    val category: AppCategory,
    val integration: IntegrationLevel,
)

interface AppCatalog {
    /** Launchable apps installed on the device, sorted by label. */
    suspend fun installedApps(): List<AppEntry>
}
