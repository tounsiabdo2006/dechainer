package io.github.warleysr.dechainer.data

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import androidx.test.core.app.ApplicationProvider
import io.github.warleysr.dechainer.DechainerDeviceAdminReceiver
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class DeviceOwnerReleaseTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val dpm: DevicePolicyManager get() = context.getSystemService(DevicePolicyManager::class.java)
    private val admin: ComponentName get() = ComponentName(context, DechainerDeviceAdminReceiver::class.java)
    private val suspendedApp = "com.example.social"
    private val suspendedSettings = "com.android.settings"

    @Before
    fun setUp() {
        shadowOf(dpm).setDeviceOwner(admin)
        shadowOf(dpm).setActiveAdmin(admin)
        listOf(suspendedApp, suspendedSettings).forEach { pkg ->
            shadowOf(context.packageManager).installPackage(PackageInfo().apply {
                packageName = pkg
                applicationInfo = ApplicationInfo().apply { packageName = pkg }
            })
        }
    }

    @Test
    fun `releaseAllPolicies unsuspends every package, including Settings, before ownership ends`() {
        dpm.setPackagesSuspended(admin, arrayOf(suspendedApp, suspendedSettings), true)
        assertTrue(dpm.isPackageSuspended(admin, suspendedApp))
        assertTrue(dpm.isPackageSuspended(admin, suspendedSettings))

        DeviceOwnerRepository.releaseAllPolicies()

        assertFalse(dpm.isPackageSuspended(admin, suspendedApp))
        assertFalse(dpm.isPackageSuspended(admin, suspendedSettings))
    }
}
