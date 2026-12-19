package com.pmdm.gameradar.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

fun encolarSincronizacion(context: Context) {
    val condiciones = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.UNMETERED)
        .setRequiresCharging(true)
        .build()

    val peticion = OneTimeWorkRequestBuilder<SincronizacionWorker>()
        .setConstraints(condiciones)
        .build()

    WorkManager.getInstance(context).enqueue(peticion)
}
