package com.cashgate.chobi.Zego.liveaudioroom.Adapter

import android.content.Context
import android.os.AsyncTask
import android.os.Build
import android.os.Environment
import android.util.Log
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class FileDownloaderTask(
    private val context: Context,
    private val position: Int,
    private val loopCount: String,
    private val str: String
) : AsyncTask<String, Void, Boolean>() {

    private var fileUrl: String = ""
    private var fileName: String = ""

    override fun doInBackground(vararg params: String?): Boolean {
        fileUrl = params[0] ?: return false
        fileName = params[1] ?: return false

        val directoryPath = "${getStorageDirectory(context)}/Chobi/Gift/Animated/"
        val directory = File(directoryPath)
        if (!directory.exists()) {
            directory.mkdirs()
        }

        var outputStream: FileOutputStream? = null
        var inputStream: InputStream? = null

        return try {
            val url = URL(fileUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connect()

            inputStream = connection.inputStream
            val file = File(directory, fileName)
            outputStream = FileOutputStream(file)

            val buffer = ByteArray(4096)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
            }

            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        } finally {
            try {
                outputStream?.close()
                inputStream?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    override fun onPostExecute(success: Boolean) {
        if (success) {
            Log.e("TAG", "File downloaded successfully")
            //showGiftTest()
        } else {
            Log.e("TAG", "File download failed")
            // giftDownloading = false
        }
    }

    fun getStorageDirectory(context: Context): String {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                ContextCompat.getExternalFilesDirs(context, null)[0].path ?: ""
            }
            else -> {
                Environment.getExternalStorageDirectory().path
            }
        }
    }
}
