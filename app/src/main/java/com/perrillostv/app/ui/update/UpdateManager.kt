package com.perrillostv.app.ui.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.google.gson.Gson
import com.perrillostv.app.BuildConfig
import com.perrillostv.app.core.AppConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val versionCode: Int = 0,
    val versionName: String = "",
    val apkUrl: String = "",
    val changelog: String? = null
)

class UpdateManager(private val context: Context) {

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    suspend fun check(manifestUrl: String = AppConstants.UPDATE_MANIFEST_URL): UpdateInfo? =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder().url(manifestUrl).build()
                http.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext null
                    val body = response.body?.string() ?: return@withContext null
                    val info = gson.fromJson(body, UpdateInfo::class.java) ?: return@withContext null
                    if (info.versionCode > BuildConfig.VERSION_CODE && info.apkUrl.isNotBlank()) info else null
                }
            }.getOrNull()
        }

    suspend fun download(info: UpdateInfo, onProgress: (Int) -> Unit): File? =
        withContext(Dispatchers.IO) {
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                ?: return@withContext null
            val destination = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                AppConstants.UPDATE_FILE_NAME
            )
            if (destination.exists()) destination.delete()

            val request = DownloadManager.Request(Uri.parse(info.apkUrl))
                .setTitle("Perrillos TV ${info.versionName}")
                .setDescription("Actualización")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(
                    context,
                    Environment.DIRECTORY_DOWNLOADS,
                    AppConstants.UPDATE_FILE_NAME
                )
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)

            val downloadId = runCatching { manager.enqueue(request) }.getOrNull()
                ?: return@withContext null

            var result: File? = null
            var finished = false
            while (!finished) {
                val cursor = manager.query(DownloadManager.Query().setFilterById(downloadId))
                cursor.use { c ->
                    if (!c.moveToFirst()) {
                        finished = true
                        return@use
                    }
                    val status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                    when (status) {
                        DownloadManager.STATUS_SUCCESSFUL -> {
                            onProgress(100)
                            result = destination
                            finished = true
                        }
                        DownloadManager.STATUS_FAILED -> finished = true
                        else -> {
                            val downloaded = c.getLong(
                                c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                            )
                            val total = c.getLong(
                                c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                            )
                            if (total > 0L) {
                                onProgress(((downloaded * 100) / total).toInt())
                            }
                        }
                    }
                }
                if (!finished) delay(600)
            }
            if (result != null && !result!!.exists()) null else result
        }

    fun install(apk: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apk
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
