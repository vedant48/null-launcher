package com.vedant.nullapp.core.model

import kotlinx.serialization.Serializable

/** A concrete side effect the agent wants to perform on the user's behalf. */
@Serializable
data class PendingAction(
    val kind: ActionKind,
    val label: String,
    val target: String,
    val risk: RiskLevel = RiskLevel.LOW,
)

@Serializable
enum class ActionKind {
    /** A validated uri opened through the platform intent system. */
    DEEP_LINK,

    /** An installed launcher activity opened by package name. */
    OPEN_APP,

    /** A query handed to the default browser. */
    WEB_SEARCH,

    /** A verified app update handed to the system installer. */
    INSTALL_UPDATE,
}

@Serializable
enum class RiskLevel {
    LOW,

    /** Money, messages to other people, or anything else that cannot be undone. */
    HIGH,
}
