package com.pmdm.gameradar.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pmdm.gameradar.data.AppContainer
import retrofit2.HttpException
import java.io.IOException

class SincronizacionWorker(ctx: Context, params: WorkerParameters) :
    CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        return try {
            val juegos = AppContainer.repository.getJuegos()
            Log.d("GameRadarSync", "Sincronizados ${juegos.size} juegos")
            Result.success()
        } catch (e: IOException) {
            Result.retry()
        } catch (e: HttpException) {
            Log.e("GameRadarSync", "Error del servidor: ${e.code()}")
            Result.failure()
        }
    }
}
