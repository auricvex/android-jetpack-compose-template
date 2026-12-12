package com.auricvex.template

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import tech.auricvex.spectro.Spectro

@HiltAndroidApp
class TemplateApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Observability first, so everything after it can be traced.
        // Console-only until an endpoint is configured (see README
        // "Observability"); never hardcode an endpoint or a token
        // here — anything shipped in the APK is public. The service
        // name is the template name, so rename.sh rewrites it
        // together with the package.
        Spectro.init {
            serviceName = "android-jetpack-compose-template"
            serviceVersion = BuildConfig.VERSION_NAME
            environment = if (BuildConfig.DEBUG) "development" else "production"
            endpoint = BuildConfig.SPECTRO_ENDPOINT.takeIf { it.isNotBlank() }
            applicationContext = this@TemplateApplication
        }
        Spectro.autoFlushOnBackground()
    }
}
