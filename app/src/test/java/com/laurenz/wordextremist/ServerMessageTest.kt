package com.laurenz.wordextremist

import com.laurenz.wordextremist.model.GameState
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

// The field names are the server's (tests/test_protocol_names.py in WordExtremistBackend).
class ServerMessageTest {
    private fun newState() = GameState(PlayerState("", "You"), PlayerState("", "Opponent"))

    private val roundMessage = JSONObject(
        """{"new_round_number": 2, "current_player_id": "8", "game_language": "es",
            "player1_server_id": "7", "player2_server_id": "8",
            "player1_state": {"id": 7, "name": "Alice", "score": 1, "mistakes_in_current_round": 2,
                              "words_played": ["hot"]},
            "player2_state": {"id": 8, "name": "Bob", "score": 0, "mistakes_in_current_round": 1,
                              "words_played": ["Boiling"]}}"""
    )

    @Test
    fun readsRoundLanguageMistakesAndWords() {
        val state = newState()
        state.updateFromJson(roundMessage, "8") // the local player is the server's player 2

        assertEquals(2, state.currentRound)
        assertEquals("es", state.language)
        assertEquals(1, state.player1.mistakesInCurrentRound)
        assertEquals(2, state.player2.mistakesInCurrentRound)
        assertEquals(listOf("Boiling"), state.wordsPlayedThisRoundByPlayer1)
        assertEquals(listOf("hot"), state.wordsPlayedThisRoundByPlayer2)
        assertEquals(setOf("boiling", "hot"), state.allWordsPlayedThisRoundSet)
    }

    @Test
    fun messagesWithoutPlayerStatesKeepTheWords() {
        val state = newState()
        state.updateFromJson(roundMessage, "7")
        state.updateFromJson(JSONObject("""{"current_player_id": "7", "game_active": true}"""), "7")

        assertEquals(listOf("hot"), state.wordsPlayedThisRoundByPlayer1)
        assertEquals(2, state.currentRound)
    }
}
