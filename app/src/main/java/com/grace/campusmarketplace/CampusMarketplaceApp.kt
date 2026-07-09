package com.grace.campusmarketplace

import android.app.Application
import com.cloudinary.android.MediaManager

class CampusMarketplaceApp : Application() {

    override fun onCreate() {
        super.onCreate()

        val config = HashMap<String, String>()

        config["cloud_name"] = "dmu5vagei"
        config["api_key"] = "982845689729858"
        config["api_secret"] = "aHkK2-WqQy8lKz-eH-eH_qM4o8k"

        MediaManager.init(this, config)
    }
}