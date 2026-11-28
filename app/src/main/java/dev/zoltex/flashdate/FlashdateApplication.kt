package dev.zoltex.flashdate

import android.app.Application
import dev.zoltex.flashdate.data.Flashdate

class FlashdateApplication : Application() {
    lateinit var flashdate: Flashdate
        private set

    override fun onCreate() {
        super.onCreate()
        flashdate = Flashdate(this)
        flashdate.watchGallery()
    }
}
