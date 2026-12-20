package io.github.warleysr.dechainer.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CriticalPackagesTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `Settings and System UI are critical`() {
        assertTrue(CriticalPackages.isCritical(context, "com.android.settings"))
        assertTrue(CriticalPackages.isCritical(context, "com.android.systemui"))
    }

    @Test
    fun `the app itself is critical`() {
        assertTrue(CriticalPackages.isCritical(context, context.packageName))
    }

    @Test
    fun `an ordinary app is not critical`() {
        assertFalse(CriticalPackages.isCritical(context, "com.example.social"))
    }

    @Test
    fun `filterSafe drops only the critical packages and keeps order`() {
        val result = CriticalPackages.filterSafe(
            context,
            listOf("com.example.social", "com.android.settings", "com.example.video")
        )
        assertEquals(listOf("com.example.social", "com.example.video"), result)
    }
}
