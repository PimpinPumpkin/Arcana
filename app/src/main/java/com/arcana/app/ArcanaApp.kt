
package com.arcana.app

import android.app.Application
import android.content.Context
import android.content.res.Resources
import android.os.Build
import com.arcana.core.data.util.AppLanguage
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ArcanaApp : Application() {

    // Keep the original system context so resources can be refreshed
    // after an in-app language change on Android 12 and below.
    private var systemBase: Context? = null
    private var localizedResources: Resources? = null
    private var resourcesVersion = -1

    override fun attachBaseContext(base: Context) {
        systemBase = base
        super.attachBaseContext(AppLanguage.wrap(base))
    }

    /**
     * Refresh localized resources after an in-app language change.
     */
    override fun getResources(): Resources {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return super.getResources()
        }

        val base = systemBase ?: return super.getResources()
        val version = AppLanguage.languageVersion.value

        if (version != resourcesVersion) {
            resourcesVersion = version
            localizedResources = AppLanguage.wrap(base).resources
        }

        return localizedResources ?: super.getResources()
    }
}
