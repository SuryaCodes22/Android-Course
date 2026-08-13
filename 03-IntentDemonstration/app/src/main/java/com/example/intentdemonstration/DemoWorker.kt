package com.example.intentdemonstration

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Environment
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class DemoWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {
    override fun doWork(): Result {
        Log.d("DemoWorker", "Starting background image download...")

        val urlString = "https://www.wsupercars.com/wallpapers-phone/Formula-1/Red-Bull-Racing/2026-Formula1-Red-Bull-Racing-RB22-003-2800p.jpg"

        return try {
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
            connection.connect()

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = connection.inputStream

                @Suppress("DEPRECATION")
                val downloadsFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

                val file = File(downloadsFolder, "rb22_${System.currentTimeMillis()}.jpg")

                file.outputStream().use { fileOut ->
                    inputStream.copyTo(fileOut)
                }

                MediaScannerConnection.scanFile(applicationContext, arrayOf(file.absolutePath), null, null)

                Log.d("DemoWorker", "Download complete! Image saved to: ${file.absolutePath}")
                Result.success()
            } else {
                Log.e("DemoWorker", "Failed to download. Code: ${connection.responseCode}")
                Result.failure()
            }
        } catch (e: Exception) {
            Log.e("DemoWorker", "Error during download", e)
            Result.retry()
        }
    }
}