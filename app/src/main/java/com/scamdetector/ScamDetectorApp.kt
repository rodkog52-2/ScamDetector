package com.scamdetector

import android.app.Application
import com.scamdetector.data.AppDatabase

class ScamDetectorApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
}
