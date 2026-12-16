package com.vedant.nulllauncher.core.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vedant.nulllauncher.core.model.ProviderKind
import com.vedant.nulllauncher.core.model.ShellPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shellDataStore by preferencesDataStore(name = "null_shell")

@Singleton
class DataStorePreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : ShellPreferencesRepository {

    private val providerKey = stringPreferencesKey("provider")

    override val provider: Flow<ProviderKind> = context.shellDataStore.data.map { prefs ->
        val stored = prefs[providerKey] ?: ProviderKind.ON_DEVICE.name
        runCatching { ProviderKind.valueOf(stored) }.getOrDefault(ProviderKind.ON_DEVICE)
    }

    override suspend fun setProvider(kind: ProviderKind) {
        context.shellDataStore.edit { prefs -> prefs[providerKey] = kind.name }
    }
}
