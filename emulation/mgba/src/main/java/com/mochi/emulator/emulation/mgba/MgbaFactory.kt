package com.mochi.emulator.emulation.mgba

import android.content.Context
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.common.model.CoreFeatures
import com.mochi.emulator.common.model.CoreInfo
import com.mochi.emulator.emulatorapi.EmulatorCore
import com.mochi.emulator.emulatorapi.EmulatorFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MgbaFactory @Inject constructor(
    private val context: Context
) : EmulatorFactory {

    override fun createCore(consoleType: ConsoleType): EmulatorCore? {
        return when (consoleType) {
            ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR, ConsoleType.GAME_BOY_ADVANCE -> MgbaCore(context)
            else -> null
        }
    }

    override fun getSupportedConsoles(): List<ConsoleType> {
        return listOf(ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR, ConsoleType.GAME_BOY_ADVANCE)
    }

    override fun getCoreInfo(consoleType: ConsoleType): CoreInfo? {
        return if (consoleType in getSupportedConsoles()) {
            CoreInfo(
                id = "mgba",
                name = "mGBA",
                version = "0.10.3",
                author = "endrift, contributors",
                license = "MPL-2.0",
                supportedConsoles = getSupportedConsoles(),
                features = CoreFeatures(
                    saveStates = true,
                    saveRam = true,
                    rewind = true,
                    fastForward = true,
                    cheats = true,
                    multiplayer = true,
                    linkCable = true,
                    netplay = false,
                    customResolution = true,
                    shaders = true,
                    filters = true,
                    touchControls = true,
                    controllerSupport = true,
                    microphone = false,
                    gyroscope = true
                )
            )
        } else null
    }
}