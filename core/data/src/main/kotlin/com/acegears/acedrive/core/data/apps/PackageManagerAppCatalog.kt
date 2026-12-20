package com.acegears.acedrive.core.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import com.acegears.acedrive.core.domain.apps.AppCatalog
import com.acegears.acedrive.core.domain.apps.AppClassifier
import com.acegears.acedrive.core.domain.apps.AppEntry
import com.acegears.acedrive.core.domain.apps.AppSignals
import com.acegears.acedrive.core.domain.apps.PlatformCategory
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Discovers launchable apps and what they can do, using only documented intents.
 * The matching `<queries>` entries live in this module's manifest.
 */
@Singleton
class PackageManagerAppCatalog @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppCatalog {

    @Suppress("DEPRECATION") // The non-deprecated overloads need API 33; these behave identically.
    override suspend fun installedApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager

        val mediaBrowsers = pm.queryIntentServices(Intent(MEDIA_BROWSER_ACTION), 0)
            .mapNotNullTo(HashSet()) { it.serviceInfo?.packageName }
        val googleNav = pm.activityPackages(Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=0,0")))
        val geo = pm.activityPackages(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0")))
        val browsers = pm.activityPackages(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).addCategory(Intent.CATEGORY_BROWSABLE),
        )

        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(launcherIntent, 0)
            .asSequence()
            .mapNotNull { it.activityInfo }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .map { info ->
                val pkg = info.packageName
                AppClassifier.classify(
                    AppSignals(
                        packageName = pkg,
                        label = runCatching { info.applicationInfo.loadLabel(pm).toString() }.getOrDefault(pkg),
                        platformCategory = platformCategory(info.applicationInfo),
                        hasMediaBrowserService = pkg in mediaBrowsers,
                        handlesGoogleNavigation = pkg in googleNav,
                        handlesGeo = pkg in geo,
                        isBrowser = pkg in browsers,
                    ),
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    @Suppress("DEPRECATION")
    private fun PackageManager.activityPackages(intent: Intent): Set<String> =
        queryIntentActivities(intent, 0).mapNotNullTo(HashSet()) { it.activityInfo?.packageName }

    private fun platformCategory(info: ApplicationInfo): PlatformCategory = when (info.category) {
        ApplicationInfo.CATEGORY_GAME -> PlatformCategory.GAME
        ApplicationInfo.CATEGORY_AUDIO -> PlatformCategory.AUDIO
        ApplicationInfo.CATEGORY_VIDEO -> PlatformCategory.VIDEO
        ApplicationInfo.CATEGORY_IMAGE -> PlatformCategory.IMAGE
        ApplicationInfo.CATEGORY_SOCIAL -> PlatformCategory.SOCIAL
        ApplicationInfo.CATEGORY_NEWS -> PlatformCategory.NEWS
        ApplicationInfo.CATEGORY_MAPS -> PlatformCategory.MAPS
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> PlatformCategory.PRODUCTIVITY
        else -> PlatformCategory.UNDEFINED
    }

    private companion object {
        const val MEDIA_BROWSER_ACTION = "android.media.browse.MediaBrowserService"
    }
}
