package dev.kubetv.core.engine.luanti

import android.app.ActivityManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import dev.kubetv.core.model.LuantiInstallState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Real Android integration for Luanti (formerly Minetest) 5.18.1:
 * - Detects whether `net.minetest.minetest` is installed on the device.
 * - Detects the device's best CPU ABI and downloads the official APK from GitHub Releases.
 * - Launches the Android system package installer via FileProvider.
 * - Launches the real playable game directly (100% free, open-source, local/offline).
 */
class LuantiEngineManager(
    private val context: Context,
) {
    val profileStore = LocalProfileStore(context)
    val detectedAbi: String = LuantiReleaseConfig.detectBestAbi()
    val isAndroidTv: Boolean = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    val totalRamMb: Int = readTotalRamMb(context)

    private val _installState = MutableStateFlow<LuantiInstallState>(LuantiInstallState.Checking)
    val installState: StateFlow<LuantiInstallState> = _installState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun refreshInstallStatus() {
        val pm = context.packageManager
        val state = try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    LuantiReleaseConfig.PACKAGE_NAME,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(LuantiReleaseConfig.PACKAGE_NAME, 0)
            }
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            LuantiInstallState.Installed(
                packageName = LuantiReleaseConfig.PACKAGE_NAME,
                versionName = info.versionName ?: LuantiReleaseConfig.VERSION,
                versionCode = code,
            )
        } catch (_: PackageManager.NameNotFoundException) {
            val cachedApk = getDownloadedApkFile()
            if (cachedApk.exists() && cachedApk.length() > MIN_VALID_APK_BYTES) {
                LuantiInstallState.ReadyToInstall(
                    apkPath = cachedApk.absolutePath,
                    abi = detectedAbi,
                )
            } else {
                LuantiInstallState.NotInstalled
            }
        }
        _installState.value = state
    }

    suspend fun downloadOfficialApk() = withContext(Dispatchers.IO) {
        val urlString = LuantiReleaseConfig.apkUrlFor(detectedAbi)
        val outFile = getDownloadedApkFile()
        outFile.parentFile?.mkdirs()

        _statusMessage.value = null
        _installState.value = LuantiInstallState.Downloading(
            abi = detectedAbi,
            progress = 0f,
            downloadedMb = 0f,
            totalMb = 17.5f,
        )

        var connection: HttpURLConnection? = null
        try {
            connection = openFollowingRedirects(urlString)
            val contentLength = connection.contentLengthLong
            val totalMb = if (contentLength > 0) contentLength / (1024f * 1024f) else 17.5f

            val tempFile = File(outFile.parentFile, "${outFile.name}.part")
            connection.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    var downloaded = 0L
                    var lastEmitMs = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmitMs > 120L || downloaded == contentLength) {
                            lastEmitMs = now
                            val progress = if (contentLength > 0) {
                                (downloaded.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0.5f
                            }
                            _installState.value = LuantiInstallState.Downloading(
                                abi = detectedAbi,
                                progress = progress,
                                downloadedMb = downloaded / (1024f * 1024f),
                                totalMb = totalMb,
                            )
                        }
                    }
                    output.flush()
                }
            }

            if (tempFile.length() < MIN_VALID_APK_BYTES) {
                tempFile.delete()
                throw IllegalStateException("El archivo descargado parece incompleto.")
            }

            if (outFile.exists()) outFile.delete()
            if (!tempFile.renameTo(outFile)) {
                tempFile.copyTo(outFile, overwrite = true)
                tempFile.delete()
            }

            _installState.value = LuantiInstallState.ReadyToInstall(
                apkPath = outFile.absolutePath,
                abi = detectedAbi,
            )
            _statusMessage.value = "Luanti ${LuantiReleaseConfig.VERSION} listo para instalar ($detectedAbi)."
        } catch (t: Throwable) {
            _installState.value = LuantiInstallState.Error(
                message = "No se pudo descargar Luanti: ${t.localizedMessage ?: "error de red"}",
            )
        } finally {
            connection?.disconnect()
        }
    }

    fun installDownloadedApk(): Boolean {
        val apkFile = getDownloadedApkFile()
        if (!apkFile.exists() || apkFile.length() < MIN_VALID_APK_BYTES) {
            _installState.value = LuantiInstallState.NotInstalled
            return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(settingsIntent)
            _statusMessage.value = "Permite 'Instalar apps desconocidas' para KubeTV y vuelve a pulsar Instalar."
            return false
        }

        return try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile,
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
            true
        } catch (t: Throwable) {
            _statusMessage.value = "Error al abrir instalador: ${t.localizedMessage}"
            false
        }
    }

    fun launchLuanti(): Boolean {
        val pm = context.packageManager
        val intent = pm.getLaunchIntentForPackage(LuantiReleaseConfig.PACKAGE_NAME)
            ?: Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(
                    LuantiReleaseConfig.PACKAGE_NAME,
                    LuantiReleaseConfig.MAIN_ACTIVITY,
                )
            }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return try {
            context.startActivity(intent)
            _statusMessage.value = null
            true
        } catch (_: ActivityNotFoundException) {
            refreshInstallStatus()
            _statusMessage.value = "Luanti aún no está instalado. Descárgalo desde el botón principal."
            false
        }
    }

    fun openExternalUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            _statusMessage.value = "No hay navegador disponible en este TV para abrir $url"
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun getDownloadedApkFile(): File {
        return File(File(context.cacheDir, "downloads"), "luanti-${LuantiReleaseConfig.VERSION}-$detectedAbi.apk")
    }

    private fun openFollowingRedirects(startUrl: String, maxRedirects: Int = 5): HttpURLConnection {
        var current = startUrl
        repeat(maxRedirects) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "KubeTV-Launcher/0.2.0 (Android)")
            }
            conn.connect()
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirección vacía ($code)")
                }
                current = location
            } else if (code in 200..299) {
                return conn
            } else {
                conn.disconnect()
                throw IllegalStateException("HTTP $code al descargar Luanti")
            }
        }
        throw IllegalStateException("Demasiadas redirecciones al descargar Luanti")
    }

    private fun readTotalRamMb(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        return (info.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1024)
    }

    companion object {
        private const val MIN_VALID_APK_BYTES = 1_000_000L
    }
}
