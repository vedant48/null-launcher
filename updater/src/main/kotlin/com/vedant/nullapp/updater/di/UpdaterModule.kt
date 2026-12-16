package com.vedant.nullapp.updater.di

import com.vedant.nullapp.updater.UpdateConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UpdaterModule {

    @Provides
    @Singleton
    fun provideUpdateConfig(): UpdateConfig = UpdateConfig()
}
