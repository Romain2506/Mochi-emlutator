package com.mochi.emulator.emulatormanager

import android.content.Context
import com.mochi.emulator.emulation.gambatte.GambatteFactory
import com.mochi.emulator.emulation.melonds.MelondsFactory
import com.mochi.emulator.emulation.mgba.MgbaFactory
import com.mochi.emulator.emulatorapi.EmulatorFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EmulatorManagerModule {

    @Provides
    @Singleton
    fun provideGambatteFactory(context: Context): GambatteFactory {
        return GambatteFactory(context)
    }

    @Provides
    @Singleton
    fun provideMgbaFactory(context: Context): MgbaFactory {
        return MgbaFactory(context)
    }

    @Provides
    @Singleton
    fun provideMelondsFactory(context: Context): MelondsFactory {
        return MelondsFactory(context)
    }

    @Provides
    @Singleton
    fun provideEmulatorFactories(
        gambatteFactory: GambatteFactory,
        mgbaFactory: MgbaFactory,
        melondsFactory: MelondsFactory
    ): List<EmulatorFactory> {
        return listOf(gambatteFactory, mgbaFactory, melondsFactory)
    }
}