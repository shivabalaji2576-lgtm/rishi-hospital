package com.example

import android.app.Application
import com.example.data.ClinicDatabase
import com.example.data.ClinicRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class ClinicApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { ClinicDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { ClinicRepository(database.userDao(), database.appointmentDao(), database.reviewDao()) }
}
