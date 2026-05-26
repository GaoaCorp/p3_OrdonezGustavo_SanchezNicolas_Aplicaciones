package com.nicolas.microinternships

import android.app.Application
import com.nicolas.microinternships.core.data.local.seed.DatabaseSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Inject

@HiltAndroidApp
class MicroInternshipsApp : Application() {

    @Inject lateinit var seeder: DatabaseSeeder

    private val appScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        seeder.seedIfEmpty(appScope)
    }
}
