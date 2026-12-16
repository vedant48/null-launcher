package com.vedant.nulllauncher.shell.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.vedant.nulllauncher.core.designsystem.theme.NullPalette
import com.vedant.nulllauncher.core.designsystem.theme.NullRadius
import com.vedant.nulllauncher.core.designsystem.theme.NullSpacing

@Composable
fun CommandBar(
    busy: Boolean,
    onSubmit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable { mutableStateOf("") }
    var showVoiceNote by remember { mutableStateOf(false) }

    fun submit() {
        val value = text.trim()
        if (value.isEmpty() || busy) return
        text = ""
        onSubmit(value)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(NullRadius.lg),
            color = NullPalette.Surface,
            border = BorderStroke(1.dp, NullPalette.Hairline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(
                    start = NullSpacing.md,
                    end = NullSpacing.xs,
                    top = NullSpacing.xs,
                    bottom = NullSpacing.xs,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (text.isEmpty()) {
                        Text(
                            text = if (busy) "Working" else "Ask for anything",
                            style = MaterialTheme.typography.bodyLarge,
                            color = NullPalette.InkFaint,
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = NullPalette.Ink),
                        cursorBrush = SolidColor(NullPalette.Ink),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { submit() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = if (busy) NullPalette.SurfaceHigh else NullPalette.Accent,
                            shape = CircleShape,
                        )
                        .clickable(enabled = !busy) { submit() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "\u2191",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (busy) NullPalette.InkFaint else NullPalette.Base,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = NullSpacing.xs),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (showVoiceNote) "Live voice lands in Phase 3" else "Voice",
                style = MaterialTheme.typography.labelSmall,
                color = if (showVoiceNote) NullPalette.Warn else NullPalette.InkFaint,
                modifier = Modifier
                    .clickable { showVoiceNote = !showVoiceNote }
                    .padding(NullSpacing.xs),
            )
        }
    }
}
