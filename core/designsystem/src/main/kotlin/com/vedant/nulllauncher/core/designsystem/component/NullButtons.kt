package com.vedant.nulllauncher.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vedant.nulllauncher.core.designsystem.theme.NullPalette
import com.vedant.nulllauncher.core.designsystem.theme.NullRadius
import com.vedant.nulllauncher.core.designsystem.theme.NullSpacing

@Composable
fun NullPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(NullRadius.pill),
        colors = ButtonDefaults.buttonColors(
            containerColor = NullPalette.Accent,
            contentColor = NullPalette.Base,
            disabledContainerColor = NullPalette.SurfaceHigh,
            disabledContentColor = NullPalette.InkFaint,
        ),
    ) {
        Text(text = text, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun NullGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(NullRadius.pill),
        border = BorderStroke(1.dp, NullPalette.Hairline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = NullPalette.InkMuted),
    ) {
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = NullSpacing.xxs),
        )
    }
}
