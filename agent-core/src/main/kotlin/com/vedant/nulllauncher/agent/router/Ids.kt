package com.vedant.nulllauncher.agent.router

import java.util.UUID

object Ids {
    fun newCardId(): String = "card-" + UUID.randomUUID().toString().take(8)

    fun newTurnId(): String = "turn-" + UUID.randomUUID().toString().take(8)
}
