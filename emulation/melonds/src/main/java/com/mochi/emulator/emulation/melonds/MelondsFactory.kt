package com.mochi.emulator.emulation.melonds

import android.content.Context
import com.mochi.emulator.common.model.ConsoleType
import com.mochi.emulator.common.model.CoreFeatures
import com.mochi.emulator.common.model.CoreInfo
import com.mochi.emulator.emulatorapi.EmulatorCore
import com.mochi.emulator.emulatorapi.EmulatorFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MelondsFactory @Inject constructor(
    private val context: Context
) : EmulatorFactory {

    override fun createCore(consoleType: ConsoleType): EmulatorCore? {
        return if (consoleType == ConsoleType.NINTENDO_DS) {
            MelondsCore(context)
        } else null
    }

    override fun getSupportedConsoles(): List<ConsoleType> {
        return listOf(ConsoleType.NINTENDO_DS)
    }

    override fun getCoreInfo(consoleType: ConsoleType): CoreInfo? {
        return if (consoleType == ConsoleType.NINTENDO_DS) {
            CoreInfo(
                id = "melonds",
                name = "melonDS",
                version = "0.9.5",
                author = "StapleButter, contributors",
                license = "GPL-3.0-or-later",
                supportedConsoles = getSupportedConsoles(),
                features = CoreFeatures(
                    saveStates = true,
                    saveRam = true,
                    rewind = true,
                    fastForward = true,
                    cheats = true,
                    multiplayer = true,
                    linkCable = false,
                    netplay = false,
                    customResolution = true,
                    shaders = true,
                    filters = true,
                    touchControls = true,
                    controllerSupport = true,
                    microphone = true,
                    gyroscope = false
                )
            )
        } else null
    }
}