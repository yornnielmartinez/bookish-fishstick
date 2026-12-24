package dev.kubetv.core.engine.luanti

import android.os.Build
import dev.kubetv.core.model.LuantiGamePreset

/**
 * Official Luanti (formerly Minetest) release metadata verified against
 * https://github.com/luanti-org/luanti/releases/tag/5.18.1
 */
object LuantiReleaseConfig {
    const val PACKAGE_NAME = "net.minetest.minetest"
    const val MAIN_ACTIVITY = "net.minetest.minetest.MainActivity"
    const val VERSION = "5.18.1"
    const val CONTENT_DB_URL = "https://content.luanti.org/packages/?type=game"

    private val apkUrlsByAbi = mapOf(
        "arm64-v8a" to "https://github.com/luanti-org/luanti/releases/download/$VERSION/luanti-$VERSION-arm64-v8a.apk",
        "armeabi-v7a" to "https://github.com/luanti-org/luanti/releases/download/$VERSION/luanti-$VERSION-armeabi-v7a.apk",
        "x86_64" to "https://github.com/luanti-org/luanti/releases/download/$VERSION/luanti-$VERSION-x86_64.apk",
        "x86" to "https://github.com/luanti-org/luanti/releases/download/$VERSION/luanti-$VERSION-x86.apk",
    )

    fun detectBestAbi(): String {
        val supported = Build.SUPPORTED_ABIS ?: emptyArray()
        for (abi in supported) {
            if (apkUrlsByAbi.containsKey(abi)) return abi
        }
        return "arm64-v8a"
    }

    fun apkUrlFor(abi: String): String {
        return apkUrlsByAbi[abi] ?: apkUrlsByAbi.getValue("arm64-v8a")
    }

    val freeGamesCatalog: List<LuantiGamePreset> = listOf(
        LuantiGamePreset(
            id = "minetest_game",
            title = "Minetest Game",
            subtitle = "Supervivencia clásica ligera · ideal para TV Box",
            contentDbUrl = "https://content.luanti.org/packages/Luanti/minetest_game/",
            tag = "OFICIAL",
            accentHex = 0xFF39D98A,
        ),
        LuantiGamePreset(
            id = "mineclonia",
            title = "Mineclonia",
            subtitle = "Supervivencia voxel completa 100% libre y offline",
            contentDbUrl = "https://content.luanti.org/packages/ryvnf/mineclonia/",
            tag = "POPULAR",
            accentHex = 0xFF56CCF2,
        ),
        LuantiGamePreset(
            id = "voxelibre",
            title = "VoxeLibre",
            subtitle = "Mundos abiertos, aldeas, biomas y redstone libre",
            contentDbUrl = "https://content.luanti.org/packages/Wuzzy/mineclone2/",
            tag = "MODOS",
            accentHex = 0xFFFFB74D,
        ),
        LuantiGamePreset(
            id = "contentdb",
            title = "Explorar ContentDB",
            subtitle = "Cientos de juegos, mapas y texturas gratis",
            contentDbUrl = CONTENT_DB_URL,
            tag = "CATÁLOGO",
            accentHex = 0xFF9B8CFF,
        ),
    )
}
