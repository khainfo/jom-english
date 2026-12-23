package com.jomenglish.app.data

import com.jomenglish.app.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStatusTest {
    private val release = AppRelease(versionCode = 7, versionName = "0.4.0", apkUrl = "https://example.com/a.apk")

    @Test fun latestOnlyAfterASuccessfulCheck() {
        assertEquals(AppStatus.LATEST, appStatus(7, release, checking = false, checkedOk = true))
        assertEquals(AppStatus.LATEST, appStatus(8, release, checking = false, checkedOk = true))
        assertEquals(AppStatus.UNKNOWN, appStatus(7, release, checking = false, checkedOk = false))
        assertEquals(AppStatus.UNKNOWN, appStatus(7, null, checking = false, checkedOk = true))
        assertEquals(AppStatus.CHECKING, appStatus(7, release, checking = true, checkedOk = true))
    }

    @Test fun aKnownNewerVersionIsShownEvenOffline() {
        assertEquals(AppStatus.NEWER_AVAILABLE, appStatus(6, release, checking = false, checkedOk = false))
        assertEquals(AppStatus.NEWER_AVAILABLE, appStatus(6, release, checking = true, checkedOk = true))
    }

    /** content.json tells phones which app is newest, so it must match this build. */
    @Test fun publishedVersionMatchesThisBuild() {
        val app = Content.bundled.app!!
        assertEquals(BuildConfig.VERSION_CODE, app.versionCode)
        assertEquals(BuildConfig.VERSION_NAME, app.versionName)
        assertTrue(app.apkUrl.endsWith("/apk/jom-english-${app.versionName}.apk"))
    }
}
