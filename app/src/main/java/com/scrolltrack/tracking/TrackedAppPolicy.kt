package com.scrolltrack.tracking

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

class ExclusionRules(private val excludedPackages: Set<String>) {
    fun isExcluded(packageName: String): Boolean = packageName in excludedPackages
}

@Singleton
class TrackedAppPolicy @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val rules: ExclusionRules by lazy {
        val excluded = mutableSetOf(
            context.packageName,
            "com.android.systemui",
            "com.google.android.googlequicksearchbox",
        )
        launcherPackage()?.let { excluded.add(it) }
        ExclusionRules(excluded)
    }

    fun isExcluded(packageName: String): Boolean = rules.isExcluded(packageName)

    private fun launcherPackage(): String? {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return context.packageManager
            .resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
    }
}
