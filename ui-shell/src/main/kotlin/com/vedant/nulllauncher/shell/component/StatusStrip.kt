package com.vedant.nulllauncher.shell.component

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.vedant.nulllauncher.core.designsystem.component.NullPill
import com.vedant.nulllauncher.core.designsystem.theme.NullPalette
import com.vedant.nulllauncher.core.model.ProviderKind
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

@Composable
fun StatusStrip(
    provider: ProviderKind,
    providerConfigured: Boolean,
    busy: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val formatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    var clock by remember { mutableStateOf(LocalTime.now()) }
    var battery by remember { mutableIntStateOf(batteryPercent(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            clock = LocalTime.now()
            battery = batteryPercent(context)
            delay(1_000)
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = clock.format(formatter),
                style = MaterialTheme.typography.headlineMedium,
                color = NullPalette.Ink,
            )
            Text(
                text = "  $battery%",
                style = MaterialTheme.typography.labelSmall,
                color = NullPalette.InkMuted,
            )
        }
        NullPill(
            text = when {
                busy -> "working"
                provider == ProviderKind.ON_DEVICE -> "on-device"
                providerConfigured -> provider.name.lowercase()
                else -> "no key"
            },
            tint = when {
                busy -> NullPalette.Warn
                providerConfigured || provider == ProviderKind.ON_DEVICE -> NullPalette.Success
                else -> NullPalette.InkFaint
            },
        )
    }
}

private fun batteryPercent(context: Context): Int {
    val intent: Intent? = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) level * 100 / scale else 0
}
