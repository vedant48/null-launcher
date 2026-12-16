package com.vedant.nulllauncher.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vedant.nulllauncher.core.designsystem.theme.NullPalette
import com.vedant.nulllauncher.core.designsystem.theme.NullRadius
import com.vedant.nulllauncher.core.designsystem.theme.NullSpacing

/** The one surface every card sits on. */
@Composable
fun NullCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(NullRadius.lg),
        color = NullPalette.Surface,
        border = BorderStroke(1.dp, NullPalette.Hairline),
    ) {
        Column(modifier = Modifier.padding(NullSpacing.lg), content = content)
    }
}
