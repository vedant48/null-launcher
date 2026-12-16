package com.vedant.nulllauncher.agent.di

import com.vedant.nulllauncher.agent.provider.AgentProvider
import com.vedant.nulllauncher.agent.provider.GeminiAgentProvider
import com.vedant.nulllauncher.agent.provider.OnDeviceAgentProvider
import com.vedant.nulllauncher.agent.provider.OpenAiAgentProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AgentCoreModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient = HttpClient(Android) {
        expectSuccess = false
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }
    }

    @Provides
    @IntoSet
    fun provideGeminiProvider(provider: GeminiAgentProvider): AgentProvider = provider

    @Provides
    @IntoSet
    fun provideOpenAiProvider(provider: OpenAiAgentProvider): AgentProvider = provider

    @Provides
    @IntoSet
    fun provideOnDeviceProvider(provider: OnDeviceAgentProvider): AgentProvider = provider
}
