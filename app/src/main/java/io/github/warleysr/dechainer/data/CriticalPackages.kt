package io.github.warleysr.dechainer.data

import android.content.Context
import android.content.Intent

/**
 * Packages that *automatic* blocking (boot/shutdown protection, focus mode, rule-based suspension)
 * must never suspend as a whole package.
 *
 * Suspending Settings, System UI, the dialer or the launcher leaves the phone without a way to
 * reach them if this app's Accessibility service doesn't come back to lift the suspension
 * (service killed, app removed, crash loop...). Activity-level screen rules still apply to these
 * packages; only the whole-package suspension is skipped. Suspending one of them by hand from
 * the Apps tab is still allowed, because that is an explicit choice.
 */
object CriticalPackages {

    internal val STATIC_PACKAGES: Set<String> = setOf(
        "com.android.settings",
        "com.android.providers.settings",
        "com.android.systemui",
        "com.android.phone",
        "com.android.server.telecom",
        "com.android.emergency",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        "com.samsung.android.incallui",
        "com.samsung.android.app.telephonyui",
        "moe.shizuku.privileged.api",
    )

    /** True when [packageName] is a system essential, this app itself, or an installed launcher. */
    fun isCritical(context: Context, packageName: String): Boolean =
        packageName in STATIC_PACKAGES ||
            packageName == context.packageName ||
            packageName in launcherPackages(context)

    /** [packages] without any critical package. */
    fun filterSafe(context: Context, packages: Collection<String>): List<String> {
        val launchers = launcherPackages(context)
        return packages.filter {
            it !in STATIC_PACKAGES && it != context.packageName && it !in launchers
        }
    }

    private fun launcherPackages(context: Context): Set<String> = runCatching {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        context.packageManager.queryIntentActivities(intent, 0)
            .map { it.activityInfo.packageName }
            .toSet()
    }.getOrDefault(emptySet())
}
