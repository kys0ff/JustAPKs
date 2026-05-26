package off.kys.justapks.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Environment
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import off.kys.justapks.model.AppInfo
import java.io.File

class ApkRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("apk_cache", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        
        val appList = apps.map { app ->
            AppInfo(
                name = pm.getApplicationLabel(app).toString(),
                packageName = app.packageName,
                isSystem = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                sourceDir = app.sourceDir
            )
        }.sortedBy { it.name.lowercase() }

        cacheApps(appList)
        appList
    }

    private suspend fun cacheApps(apps: List<AppInfo>) = withContext(Dispatchers.IO) {
        val jsonString = json.encodeToString(apps)
        prefs.edit { putString("cached_apps", jsonString) }
    }

    suspend fun getCachedApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val jsonString = prefs.getString("cached_apps", null) ?: return@withContext emptyList()
        try {
            json.decodeFromString<List<AppInfo>>(jsonString)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun extractApk(appInfo: AppInfo): Result<String> = withContext(Dispatchers.IO) {
        try {
            val sourceFile = File(appInfo.sourceDir)
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val destFile = File(downloadsDir, "${appInfo.name}_${appInfo.packageName}.apk")

            sourceFile.copyTo(destFile, overwrite = true)
            Result.success(destFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}