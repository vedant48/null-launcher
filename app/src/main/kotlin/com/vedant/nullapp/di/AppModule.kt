package com.vedant.nullapp.di

import com.vedant.nullapp.agent.provider.AgentConfig
import com.vedant.nullapp.updater.AppVersion
import com.vedant.nullapp.agent.provider.AgentKeys
import com.vedant.nullapp.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Keys are read at build time from local.properties or the environment, never
 * committed. An empty key simply means that provider is unavailable and the
 * shell falls back to on-device answers.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAgentKeys(): AgentKeys = AgentKeys(
        gemini = BuildConfig.GEMINI_API_KEY,
        openAi = BuildConfig.OPENAI_API_KEY,
    )

    @Provides
    @Singleton
    fun provideAppVersion(): AppVersion = AppVersion(BuildConfig.VERSION_CODE, BuildConfig.VERSION_NAME)

    @Provides
    @Singleton
    fun provideAgentConfig(): AgentConfig = AgentConfig(
        geminiModel = BuildConfig.GEMINI_MODEL,
        openAiModel = BuildConfig.OPENAI_MODEL,
    )
}
