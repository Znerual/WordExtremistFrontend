package com.laurenz.wordextremist.model

import org.json.JSONObject

/**
 * The websocket messages of the backend (app/services/game_service.py there). The names must match
 * exactly: a message or field with another name is silently ignored.
 */
object ServerEvent {
    const val GAME_SETUP_READY = "game_setup_ready"
    const val GAME_STATE_RECONNECT = "game_state_reconnect"
    const val ROUND_STARTED = "round_started"
    const val NEW_ROUND_STARTED = "new_round_started"
    const val VALIDATION_RESULT = "validation_result"
    const val JUDGE_UNAVAILABLE = "judge_unavailable"
    const val OPPONENT_MISTAKE = "opponent_mistake"
    const val OPPONENT_TURN_ENDED = "opponent_turn_ended"
    const val TIMEOUT = "timeout"
    const val GAME_OVER = "game_over"
    const val PLAYER_DISCONNECTED_INFORM = "player_disconnected_inform"
    const val EMOJI_BROADCAST = "emoji_broadcast"
    const val INFO_MESSAGE_TO_PLAYER = "info_message_to_player"
    const val ERROR_MESSAGE_TO_PLAYER = "error_message_to_player"
    const val ERROR_MESSAGE_BROADCAST = "error_message_broadcast"
    const val ERROR = "error"

    val ALL = setOf(
        GAME_SETUP_READY, GAME_STATE_RECONNECT, ROUND_STARTED, NEW_ROUND_STARTED, VALIDATION_RESULT,
        JUDGE_UNAVAILABLE, OPPONENT_MISTAKE, OPPONENT_TURN_ENDED, TIMEOUT, GAME_OVER,
        PLAYER_DISCONNECTED_INFORM, EMOJI_BROADCAST, INFO_MESSAGE_TO_PLAYER, ERROR_MESSAGE_TO_PLAYER,
        ERROR_MESSAGE_BROADCAST, ERROR
    )
}

/** What the app sends: {"action_type": ..., "payload": {...}}. */
object ClientAction {
    const val CLIENT_READY = "client_ready"
    const val SUBMIT_WORD = "submit_word"
    const val SEND_EMOJI = "send_emoji"

    fun message(actionType: String, payload: Map<String, Any?>?) = JSONObject().apply {
        put("action_type", actionType)
        if (payload != null) {
            put("payload", JSONObject(payload))
        }
    }
}

/** The text of an "error" message, which the server sends at the top level or inside "payload". */
fun serverErrorText(message: JSONObject): String {
    val text = message.optJSONObject("payload")?.optString("message").orEmpty()
    return text.ifEmpty { message.optString("message") }.ifEmpty { "Unknown server error" }
}

/** A "game_over" payload as seen by the local player, who may be the server's player 1 or 2. */
data class GameOver(
    val winnerId: String?,
    val ownScore: Int,
    val opponentScore: Int,
    val reason: RoundEndReason
) {
    companion object {
        fun from(payload: JSONObject, localPlayerId: String): GameOver {
            val first = payload.getInt("player1_final_score")
            val second = payload.getInt("player2_final_score")
            val isSecond = payload.optString("player2_server_id") == localPlayerId
            return GameOver(
                winnerId = if (payload.isNull("game_winner_id")) null else payload.getString("game_winner_id"),
                ownScore = if (isSecond) second else first,
                opponentScore = if (isSecond) first else second,
                reason = RoundEndReason.fromValue(payload.optString("reason"))
            )
        }
    }
}
