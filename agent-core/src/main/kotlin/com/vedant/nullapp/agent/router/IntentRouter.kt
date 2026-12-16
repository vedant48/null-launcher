package com.vedant.nullapp.agent.router

import com.vedant.nullapp.agent.link.DeepLinkPolicy
import com.vedant.nullapp.agent.link.ExecutionResult
import com.vedant.nullapp.agent.link.InstalledAppLookup
import com.vedant.nullapp.agent.link.LinkDecision
import com.vedant.nullapp.agent.link.LinkExecutor
import com.vedant.nullapp.agent.provider.AgentRequest
import com.vedant.nullapp.agent.provider.ProviderRegistry
import com.vedant.nullapp.agent.provider.ProviderResult
import com.vedant.nullapp.core.model.ActionConfirmCard
import com.vedant.nullapp.core.model.ActionKind
import com.vedant.nullapp.core.model.PendingAction
import com.vedant.nullapp.core.model.ProviderKind
import com.vedant.nullapp.core.model.RiskLevel
import com.vedant.nullapp.core.model.RouteSource
import com.vedant.nullapp.core.model.SummaryCard
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Routes one command. Fast paths run first and execute immediately when they
 * are reversible; anything the model proposes has to pass the same link policy
 * and, if irreversible, comes back as a card that waits for a tap.
 */
@Singleton
class IntentRouter @Inject constructor(
    private val matcher: FastPathMatcher,
    private val linkExecutor: LinkExecutor,
    private val appLookup: InstalledAppLookup,
    private val providers: ProviderRegistry,
) {

    suspend fun route(
        prompt: String,
        providerKind: ProviderKind,
        recentPrompts: List<String> = emptyList(),
    ): RouterOutcome {
        val text = prompt.trim()
        if (text.isEmpty()) return RouterOutcome(RouteSource.FAST_PATH, error = "Nothing to run")

        when (val match = matcher.match(text)) {
            is FastPathMatch.OpenApp -> {
                val app = appLookup.findPackage(match.appName)
                if (app != null) {
                    return executeAction(
                        PendingAction(ActionKind.OPEN_APP, app.label, app.packageName),
                        RouteSource.FAST_PATH,
                    )
                }
                return RouterOutcome(
                    source = RouteSource.FAST_PATH,
                    card = SummaryCard(
                        id = Ids.newCardId(),
                        headline = "No app called \"${match.appName}\"",
                        body = "Null checked the apps installed on this phone and did not find it. Say the exact name, or tell me what you want to do instead.",
                    ),
                )
            }

            is FastPathMatch.OpenLink -> {
                return when (val decision = DeepLinkPolicy.validate(match.uri)) {
                    is LinkDecision.Allowed -> {
                        val action = PendingAction(ActionKind.DEEP_LINK, match.label, decision.uri, match.risk)
                        if (match.risk == RiskLevel.HIGH) {
                            awaitConfirmation(action, RouteSource.FAST_PATH)
                        } else {
                            executeAction(action, RouteSource.FAST_PATH)
                        }
                    }

                    is LinkDecision.Rejected -> RouterOutcome(
                        RouteSource.FAST_PATH,
                        error = "That link is not allowed: ${decision.reason}",
                    )
                }
            }

            is FastPathMatch.WebSearch -> return executeAction(
                PendingAction(ActionKind.WEB_SEARCH, "Search the web", match.query),
                RouteSource.FAST_PATH,
            )

            null -> Unit
        }

        val provider = providers.resolve(providerKind)
        val source = if (provider.kind == ProviderKind.ON_DEVICE) RouteSource.ON_DEVICE else RouteSource.MODEL
        return when (val result = provider.respond(AgentRequest(text, recentPrompts))) {
            is ProviderResult.Cards -> {
                val card = result.cards.firstOrNull()
                when {
                    card == null -> RouterOutcome(source, error = "The model returned no card")
                    card is ActionConfirmCard -> when (val decision = DeepLinkPolicy.validate(card.action.target)) {
                        is LinkDecision.Allowed -> awaitConfirmation(card.action.copy(target = decision.uri), source)
                        is LinkDecision.Rejected -> RouterOutcome(
                            source,
                            error = "The model asked for a blocked action: ${decision.reason}",
                        )
                    }

                    else -> RouterOutcome(source, card = card)
                }
            }

            is ProviderResult.Failure -> RouterOutcome(source, error = result.message)
        }
    }

    /** Runs an action the user just approved. */
    suspend fun confirm(action: PendingAction, source: RouteSource = RouteSource.MODEL): RouterOutcome {
        val validated = when (val decision = DeepLinkPolicy.validate(action.target)) {
            is LinkDecision.Allowed -> action.copy(target = decision.uri)
            is LinkDecision.Rejected -> return RouterOutcome(source, error = "That action is not allowed: ${decision.reason}")
        }
        return executeAction(validated, source)
    }

    private fun awaitConfirmation(pending: PendingAction, source: RouteSource): RouterOutcome {
        val card = ActionConfirmCard(
            id = Ids.newCardId(),
            headline = pending.label,
            detail = when (pending.risk) {
                RiskLevel.HIGH -> "This cannot be undone. Null will not run it until you tap."
                RiskLevel.LOW -> "Null can do this now."
            },
            action = pending,
        )
        return RouterOutcome(source, card = card, pendingAction = pending)
    }

    private suspend fun executeAction(action: PendingAction, source: RouteSource): RouterOutcome =
        when (val result = linkExecutor.open(action)) {
            is ExecutionResult.Opened -> RouterOutcome(
                source,
                card = executedCard(action),
                execution = result,
            )

            is ExecutionResult.Failed -> RouterOutcome(
                source,
                card = SummaryCard(
                    id = Ids.newCardId(),
                    headline = "Could not run that",
                    body = result.reason,
                ),
                execution = result,
                error = result.reason,
            )
        }

    private fun executedCard(action: PendingAction): SummaryCard = when (action.kind) {
        ActionKind.OPEN_APP -> SummaryCard(
            id = Ids.newCardId(),
            headline = "Opened ${action.label}",
            body = "Launched straight from the shell, no drawer.",
            bullets = listOf(action.target),
        )

        ActionKind.DEEP_LINK -> SummaryCard(
            id = Ids.newCardId(),
            headline = "Opened ${action.label}",
            body = "Handled by the app that owns this link.",
            bullets = listOf(action.target),
        )

        ActionKind.WEB_SEARCH -> SummaryCard(
            id = Ids.newCardId(),
            headline = "Searching",
            body = "Handed the query to your browser.",
            bullets = listOf(action.target),
        )

        ActionKind.INSTALL_UPDATE -> SummaryCard(
            id = Ids.newCardId(),
            headline = "Update started",
            body = "A verified APK went to the system installer.",
            bullets = listOf(action.target),
        )
    }
}
