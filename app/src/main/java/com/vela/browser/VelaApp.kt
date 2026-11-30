package com.vela.browser

import android.app.Application
import com.vela.browser.data.BrowserStorage

class VelaApp : Application() {
    lateinit var storage: BrowserStorage
        private set

    override fun onCreate() {
        super.onCreate()
        storage = BrowserStorage(this)
    }
}
