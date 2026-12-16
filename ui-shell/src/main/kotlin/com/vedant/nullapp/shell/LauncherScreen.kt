package com.vedant.nullapp.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vedant.nullapp.core.designsystem.R
import com.vedant.nullapp.core.designsystem.theme.NullPalette
import com.vedant.nullapp.core.designsystem.theme.NullRadius
import com.vedant.nullapp.core.designsystem.theme.NullSpacing
import com.vedant.nullapp.core.model.TurnRecord
import com.vedant.nullapp.core.model.TurnStatus
import com.vedant.nullapp.updater.UpdateState
import com.vedant.nullapp.shell.card.ActionConfirmCardView
import com.vedant.nullapp.shell.card.CardHost
import com.vedant.nullapp.shell.component.CommandBar
import com.vedant.nullapp.shell.component.StatusStrip

@Composable
fun LauncherRoute(
    command: String? = null,
    viewModel: LauncherViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(command) {
        if (!command.isNullOrBlank()) viewModel.submit(command)
    }
    val context = LocalContext.current
    LauncherScreen(
        state = state,
        onSubmit = viewModel::submit,
        onConfirm = viewModel::confirm,
        onDismiss = viewModel::dismiss,
        onDismissError = viewModel::dismissError,
        onRequestUpdate = viewModel::requestUpdate,
        onDismissUpdate = viewModel::dismissUpdate,
        onAllowInstalls = { context.startActivity(viewModel.updatePermissionIntent()) },
    )
}

@Composable
fun LauncherScreen(
    state: LauncherUiState,
    onSubmit: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onDismissError: () -> Unit,
    onRequestUpdate: () -> Unit = {},
    onDismissUpdate: () -> Unit = {},
    onAllowInstalls: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NullPalette.Base)
            .systemBarsPadding()
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = NullSpacing.lg),
        ) {
            StatusStrip(
                provider = state.provider,
                providerConfigured = state.providerConfigured,
                busy = state.busy,
                modifier = Modifier.padding(top = NullSpacing.md),
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val pending = state.pending
                when {
                    pending != null -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = NullSpacing.lg),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        ActionConfirmCardView(
                            card = pending,
                            interactive = true,
                            onConfirm = onConfirm,
                            onDismiss = onDismiss,
                        )
                    }

                    state.turns.isEmpty() -> EmptyState(onSubmit = onSubmit)

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = NullSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(NullSpacing.md),
                    ) {
                        items(state.turns, key = { it.id }) { turn ->
                            TurnItem(turn = turn)
                        }
                    }
                }
            }

            UpdateRow(
                update = state.update,
                canInstall = state.canInstallUpdate,
                onGet = onRequestUpdate,
                onAllow = onAllowInstalls,
                onDismiss = onDismissUpdate,
            )

            state.error?.let { message ->
                ErrorStrip(message = message, onDismiss = onDismissError)
            }

            CommandBar(
                busy = state.busy,
                onSubmit = onSubmit,
                modifier = Modifier.padding(vertical = NullSpacing.md),
            )
        }
    }
}

@Composable
private fun TurnItem(turn: TurnRecord) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = turn.prompt,
                style = MaterialTheme.typography.labelSmall,
                color = NullPalette.InkFaint,
            )
            if (turn.status == TurnStatus.DISMISSED || turn.status == TurnStatus.FAILED) {
                Text(
                    text = turn.status.name.lowercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = NullPalette.InkFaint,
                )
            }
        }
        Spacer(modifier = Modifier.height(NullSpacing.xs))
        val card = turn.card
        if (card != null) {
            CardHost(
                card = card,
                interactive = false,
                onConfirm = {},
                onDismiss = {},
            )
        }
    }
}

@Composable
private fun EmptyState(onSubmit: (String) -> Unit) {
    val suggestions = listOf(
        "open maps",
        "directions to Indiranagar",
        "play lofi beats on spotify",
        "search kotlin flows",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = NullSpacing.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.null_lockup),
            contentDescription = "Null",
            modifier = Modifier.fillMaxWidth(0.46f),
        )
        Text(
            text = "No drawer. No feed. Say what you need.",
            style = MaterialTheme.typography.bodyMedium,
            color = NullPalette.InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = NullSpacing.lg),
        )
        Column(
            modifier = Modifier.padding(top = NullSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(NullSpacing.xs),
        ) {
            suggestions.forEach { suggestion ->
                Surface(
                    shape = RoundedCornerShape(NullRadius.pill),
                    color = NullPalette.Surface,
                    modifier = Modifier.clickable { onSubmit(suggestion) },
                ) {
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NullPalette.InkMuted,
                        modifier = Modifier.padding(
                            horizontal = NullSpacing.md,
                            vertical = NullSpacing.xs,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateRow(
    update: UpdateState,
    canInstall: Boolean,
    onGet: () -> Unit,
    onAllow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val message: String
    val actionLabel: String
    val action: () -> Unit
    when (update) {
        is UpdateState.Available -> {
            message = "Null ${update.versionName} is out"
            actionLabel = if (canInstall) "Get it" else "Allow installs"
            action = if (canInstall) onGet else onAllow
        }
        is UpdateState.Downloading -> {
            message = "Downloading the update"
            actionLabel = ""
            action = {}
        }
        is UpdateState.Ready -> {
            message = "Installer opened for ${update.versionName}"
            actionLabel = "Dismiss"
            action = onDismiss
        }
        is UpdateState.Failed -> {
            message = update.message
            actionLabel = "Dismiss"
            action = onDismiss
        }
        UpdateState.Checking, UpdateState.Idle -> return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = NullSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = if (update is UpdateState.Failed) NullPalette.Danger else NullPalette.InkMuted,
        )
        if (actionLabel.isNotEmpty()) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelSmall,
                color = NullPalette.Ink,
                modifier = Modifier
                    .clickable { action() }
                    .padding(NullSpacing.xs),
            )
        }
    }
}

@Composable
private fun ErrorStrip(message: String, onDismiss: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(NullRadius.md),
        color = NullPalette.SurfaceHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDismiss() },
    ) {
        Row(
            modifier = Modifier.padding(NullSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = NullPalette.Danger,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "dismiss",
                style = MaterialTheme.typography.labelSmall,
                color = NullPalette.InkFaint,
                modifier = Modifier.padding(start = NullSpacing.sm),
            )
        }
    }
}
