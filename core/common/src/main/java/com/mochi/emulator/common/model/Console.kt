package com.mochi.emulator.common.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class ConsoleType(val id: String, val displayName: String, val shortName: String) {
    GAME_BOY("gb", "Game Boy", "GB"),
    GAME_BOY_COLOR("gbc", "Game Boy Color", "GBC"),
    GAME_BOY_ADVANCE("gba", "Game Boy Advance", "GBA"),
    NINTENDO_DS("nds", "Nintendo DS", "NDS")
}

@Serializable
@Entity(tableName = "consoles")
data class Console(
    @PrimaryKey val type: ConsoleType = ConsoleType.GAME_BOY,
    val displayName: String = type.displayName,
    val shortName: String = type.shortName,
    val supportedExtensions: List<String> = type.defaultExtensions(),
    val coreId: String = type.defaultCoreId(),
    val isEnabled: Boolean = true
) {
    companion object {
        fun createDefault(type: ConsoleType): Console {
            return Console(
                type = type,
                supportedExtensions = type.defaultExtensions(),
                coreId = type.defaultCoreId()
            )
        }
    }
}

@Serializable
data class CoreInfo(
    val id: String,
    val name: String,
    val version: String,
    val author: String,
    val license: String,
    val supportedConsoles: List<ConsoleType>,
    val features: CoreFeatures
)

@Serializable
data class CoreFeatures(
    val saveStates: Boolean = true,
    val saveRam: Boolean = true,
    val rewind: Boolean = false,
    val fastForward: Boolean = true,
    val cheats: Boolean = false,
    val multiplayer: Boolean = false,
    val linkCable: Boolean = false,
    val netplay: Boolean = false,
    val customResolution: Boolean = false,
    val shaders: Boolean = false,
    val filters: Boolean = true,
    val touchControls: Boolean = true,
    val controllerSupport: Boolean = true,
    val microphone: Boolean = false,
    val gyroscope: Boolean = false,
)

@Serializable
data class EmulatorConfig(
    val consoleType: ConsoleType,
    val coreId: String,
    val coreOptions: Map<String, String> = emptyMap(),
    val graphicsOptions: GraphicsOptions = GraphicsOptions(),
    val audioOptions: AudioOptions = AudioOptions(),
    val controlOptions: ControlOptions = ControlOptions(),
)

@Serializable
data class GraphicsOptions(
    val resolutionScale: Float = 1.0f,
    val aspectRatio: AspectRatio = AspectRatio.ORIGINAL,
    val filter: FilterType = FilterType.NONE,
    val shader: String? = null,
    val vsync: Boolean = true,
    val fullscreen: Boolean = true,
    val screenLayout: ScreenLayout = ScreenLayout.AUTO,
    val swapScreens: Boolean = false,
    val gapSize: Int = 0,
)

@Serializable
enum class AspectRatio {
    ORIGINAL("Original", 1.0f),
    FOUR_THREE("4:3", 4.0f/3.0f),
    SIXTEEN_NINE("16:9", 16.0f/9.0f),
    THREE_TWO("3:2", 3.0f/2.0f),
    FILL("Fill Screen", -1.0f);

    val displayName: String
    val ratio: Float
    constructor(displayName: String, ratio: Float) {
        this.displayName = displayName
        this.ratio = ratio
    }
}

@Serializable
enum class FilterType {
    NONE("None"),
    BILINEAR("Bilinear"),
    HQ2X("HQ2x"),
    HQ3X("HQ3x"),
    HQ4X("HQ4x"),
    SCALE2X("Scale2x"),
    SCALE3X("Scale3x"),
    XBR("xBR"),
    XBRZ("xBRZ"),
    EAGLE("Eagle"),
    SCALEHQ("ScaleHQ"),
    LCD_GRID("LCD Grid"),
    LCD_DOT("LCD Dot"),
    CRT("CRT"),
    CRT_SCANLINES("CRT Scanlines"),
    CRT_PIXEL("CRT Pixel");

    val displayName: String
    constructor(displayName: String) {
        this.displayName = displayName
    }
}

@Serializable
enum class ScreenLayout {
    AUTO("Auto"),
    VERTICAL("Vertical"),
    HORIZONTAL("Horizontal"),
    SIDE_BY_SIDE("Side by Side"),
    TOP_LARGE("Top Large"),
    BOTTOM_LARGE("Bottom Large"),
    SINGLE_TOP("Single Top"),
    SINGLE_BOTTOM("Single Bottom");

    val displayName: String
    constructor(displayName: String) {
        this.displayName = displayName
    }
}

@Serializable
data class AudioOptions(
    val volume: Float = 1.0f,
    val latency: Int = 100,
    val interpolation: Boolean = true,
    val highQuality: Boolean = true,
)

@Serializable
data class ControlOptions(
    val touchControlsEnabled: Boolean = true,
    val controllerProfile: String? = null,
    val customMapping: Map<String, String> = emptyMap(),
    val hapticFeedback: Boolean = true,
)

fun ConsoleType.defaultExtensions(): List<String> = when (this) {
    ConsoleType.GAME_BOY -> listOf("gb")
    ConsoleType.GAME_BOY_COLOR -> listOf("gbc", "gb")
    ConsoleType.GAME_BOY_ADVANCE -> listOf("gba")
    ConsoleType.NINTENDO_DS -> listOf("nds", "zip", "7z", "rar")
}

fun ConsoleType.defaultCoreId(): String = when (this) {
    ConsoleType.GAME_BOY -> "gambatte"
    ConsoleType.GAME_BOY_COLOR -> "gambatte"
    ConsoleType.GAME_BOY_ADVANCE -> "mgba"
    ConsoleType.NINTENDO_DS -> "melonds"
}

@Serializable
data class GameMetadata(
    val title: String,
    val consoleType: ConsoleType,
    val region: String? = null,
    val developer: String? = null,
    val publisher: String? = null,
    val releaseDate: String? = null,
    val genre: String? = null,
    val description: String? = null,
    val players: Int = 1,
    val serial: String? = null,
    val crc32: String? = null,
    val md5: String? = null,
    val sha1: String? = null,
)