package com.lipistudio.sellerprofitstudio

import android.app.Application
import com.lipistudio.sellerprofitstudio.data.ScenarioStore

class SellerProfitApp : Application() {
    lateinit var scenarioStore: ScenarioStore
        private set

    override fun onCreate() {
        super.onCreate()
        scenarioStore = ScenarioStore(this)
    }
}
