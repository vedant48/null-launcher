package com.vedant.nulllauncher.core.data.di

import android.content.Context
import androidx.room.Room
import com.vedant.nulllauncher.agent.link.InstalledAppLookup
import com.vedant.nulllauncher.agent.link.LinkExecutor
import com.vedant.nulllauncher.core.data.db.NullDatabase
import com.vedant.nulllauncher.core.data.db.TurnDao
import com.vedant.nulllauncher.core.data.link.AndroidLinkExecutor
import com.vedant.nulllauncher.core.data.prefs.DataStorePreferencesRepository
import com.vedant.nulllauncher.core.data.repo.RoomTurnHistoryRepository
import com.vedant.nulllauncher.core.model.ShellPreferencesRepository
import com.vedant.nulllauncher.core.model.TurnHistoryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindTurnHistoryRepository(impl: RoomTurnHistoryRepository): TurnHistoryRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: DataStorePreferencesRepository): ShellPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindLinkExecutor(impl: AndroidLinkExecutor): LinkExecutor

    @Binds
    @Singleton
    abstract fun bindInstalledAppLookup(impl: AndroidLinkExecutor): InstalledAppLookup

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): NullDatabase =
            Room.databaseBuilder(context, NullDatabase::class.java, "null.db").build()

        @Provides
        fun provideTurnDao(database: NullDatabase): TurnDao = database.turnDao()
    }
}
