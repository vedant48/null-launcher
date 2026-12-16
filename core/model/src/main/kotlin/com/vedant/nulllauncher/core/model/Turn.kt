package com.vedant.nulllauncher.core.model

/** One command from the user and whatever the shell produced for it. */
data class TurnRecord(
    val id: String,
    val prompt: String,
    val card: GenUiCard?,
    val createdAt: Long,
    val status: TurnStatus,
    val source: RouteSource,
)

enum class TurnStatus {
    ANSWERED,
    AWAITING_CONFIRMATION,
    EXECUTED,
    DISMISSED,
    FAILED,
}

/** Which layer answered: a deterministic fast path, the model, or the on-device fallback. */
enum class RouteSource {
    FAST_PATH,
    MODEL,
    ON_DEVICE,
}
