package com.laurenz.wordextremist

import com.laurenz.wordextremist.model.ClientAction
import com.laurenz.wordextremist.model.GameOver
import com.laurenz.wordextremist.model.RoundEndReason
import com.laurenz.wordextremist.model.ServerEvent
import com.laurenz.wordextremist.model.serverErrorText
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerProtocolTest {
    // The same list as tests/test_protocol_names.py in WordExtremistBackend, plus "error".
    @Test
    fun eventNamesMatchTheServer() {
        assertEquals(
            setOf(
                "game_setup_ready", "game_state_reconnect", "round_started", "new_round_started",
                "validation_result", "judge_unavailable", "opponent_mistake", "opponent_turn_ended",
                "timeout", "game_over", "player_disconnected_inform", "emoji_broadcast",
                "info_message_to_player", "error_message_to_player", "error_message_broadcast", "error"
            ),
            ServerEvent.ALL
        )
    }

    @Test
    fun actionsUseTheNamesTheServerKnows() {
        assertEquals("client_ready", ClientAction.CLIENT_READY)
        assertEquals("send_emoji", ClientAction.SEND_EMOJI)
        val message = ClientAction.message(ClientAction.SUBMIT_WORD, mapOf("word" to "hot"))
        assertEquals("submit_word", message.getString("action_type"))
        assertEquals("hot", message.getJSONObject("payload").getString("word"))
    }

    private val gameOver = JSONObject(
        """{"game_winner_id": "8", "player1_server_id": "7", "player2_server_id": "8",
            "player1_final_score": 0, "player2_final_score": 2, "reason": "double_timeout"}"""
    )

    @Test
    fun gameOverIsSeenFromTheLocalPlayer() {
        assertEquals(GameOver("8", 2, 0, RoundEndReason.DOUBLE_TIMEOUT), GameOver.from(gameOver, "8"))
        assertEquals(GameOver("8", 0, 2, RoundEndReason.DOUBLE_TIMEOUT), GameOver.from(gameOver, "7"))
    }

    @Test
    fun drawHasNoWinner() {
        gameOver.put("game_winner_id", JSONObject.NULL)
        assertNull(GameOver.from(gameOver, "7").winnerId)
    }

    @Test
    fun errorTextIsReadFromBothShapes() {
        assertEquals("a", serverErrorText(JSONObject("""{"type": "error", "message": "a"}""")))
        assertEquals("b", serverErrorText(JSONObject("""{"type": "error", "payload": {"message": "b"}}""")))
    }
}
