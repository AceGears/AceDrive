package com.acegears.acedrive.core.domain.apps

import org.junit.Assert.assertEquals
import org.junit.Test

class AppClassifierTest {

    private fun classify(signals: AppSignals) = AppClassifier.classify(signals)

    @Test
    fun `media browser app is audio with media integration`() {
        val entry = classify(AppSignals("a.music", "Music", hasMediaBrowserService = true))
        assertEquals(AppCategory.AUDIO, entry.category)
        assertEquals(IntegrationLevel.MEDIA_BROWSER, entry.integration)
    }

    @Test
    fun `audio app without media browser is launch only`() {
        val entry = classify(AppSignals("a.radio", "Radio", platformCategory = PlatformCategory.AUDIO))
        assertEquals(AppCategory.AUDIO, entry.category)
        assertEquals(IntegrationLevel.LAUNCH_ONLY, entry.integration)
    }

    @Test
    fun `navigation intent handler is navigation`() {
        val entry = classify(AppSignals("a.maps", "Maps", handlesGoogleNavigation = true, handlesGeo = true))
        assertEquals(AppCategory.NAVIGATION, entry.category)
        assertEquals(IntegrationLevel.NAVIGATION_INTENT, entry.integration)
    }

    @Test
    fun `geo handler alone is not navigation`() {
        val entry = classify(AppSignals("a.taxi", "Taxi", handlesGeo = true))
        assertEquals(AppCategory.OTHER, entry.category)
        assertEquals(IntegrationLevel.LAUNCH_ONLY, entry.integration)
    }

    @Test
    fun `video wins over media browser so it stays parked only`() {
        val entry = classify(
            AppSignals("a.video", "Video", platformCategory = PlatformCategory.VIDEO, hasMediaBrowserService = true),
        )
        assertEquals(AppCategory.VIDEO, entry.category)
        assertEquals(IntegrationLevel.LAUNCH_ONLY, entry.integration)
    }

    @Test
    fun `known video package without declared category is video`() {
        assertEquals(AppCategory.VIDEO, classify(AppSignals("com.netflix.mediaclient", "Netflix")).category)
    }

    @Test
    fun `browser is detected`() {
        assertEquals(AppCategory.BROWSER, classify(AppSignals("a.browser", "Browser", isBrowser = true)).category)
    }

    @Test
    fun `unclassified app is other and launch only`() {
        val entry = classify(AppSignals("a.thing", "Thing"))
        assertEquals(AppCategory.OTHER, entry.category)
        assertEquals(IntegrationLevel.LAUNCH_ONLY, entry.integration)
    }
}
