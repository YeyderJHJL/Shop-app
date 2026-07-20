package com.danp.shop_app

import android.app.Application
import com.danp.shop_app.di.AppContainer
import com.danp.shop_app.di.AppContainerImpl

class ShopApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainerImpl(this)
    }
}
