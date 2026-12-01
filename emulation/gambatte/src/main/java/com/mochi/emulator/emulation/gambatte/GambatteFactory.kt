package com.mochi.emulator.emulation.gambatte

import android.content.Context
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.common.model.CoreFeatures
import com.mochi.emulator.common.model.CoreInfo
import com.mochi.emulator.emulatorapi.EmulatorCore
import com.mochi.emulator.emulatorapi.EmulatorFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GambatteFactory @Inject constructor(
    private val context: Context
) : EmulatorFactory {

    override fun createCore(consoleType: ConsoleType): EmulatorCore? {
        return when (consoleType) {
            ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR -> GambatteCore(context)
            else -> null
        }
    }

    override fun getSupportedConsoles(): List<ConsoleType> {
        return listOf(ConsoleType.GAME_BOY, ConsoleType.GAME_BOY_COLOR)
    }

    override fun getCoreInfo(consoleType: ConsoleType): CoreInfo? {
        return if (consoleType in getSupportedConsoles()) {
            CoreInfo(
                id = "gambatte",
                name = "Gambatte",
                version = "0.5.0",
                author = "Sinamas, contributors",
                license = "GPL-2.0-or-later",
                supportedConsoles = getSupportedConsoles(),
                features = CoreFeatures(
                    saveStates = true,
                    saveRam = true,
                    rewind = false,
                    fastForward = true,
                    cheats = true,
                    multiplayer = false,
                    linkCable = false,
                    netplay = false,
                    customResolution = false,
                    shaders = false,
                    filters = true,
                    touchControls = true,
                    controllerSupport = true,
                    microphone = false,
                    gyroscope = false
                )
            )
        } else null
    }
}