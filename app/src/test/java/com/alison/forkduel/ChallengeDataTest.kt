package com.alison.forkduel

import com.alison.forkduel.data.ChallengeRepository
import com.alison.forkduel.navigation.DuelResultRoute
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

// Checks the mocked data layer and the route serialization without a device.
class ChallengeDataTest {

    @Test
    fun mockJson_decodesIntoChallenges_withNullableFieldsPreserved() = runBlocking {
        val repository = ChallengeRepository(simulateFirstRequestFailure = false)

        val challenges = repository.fetchDailyChallenges()

        assertEquals(5, challenges.size)
        // "Valid parentheses" has "difficulty": null in the JSON.
        assertNull(challenges.first { it.id == 3 }.difficulty)
        // "FizzBuzz" doesn't have the "estimatedMinutes" key at all.
        assertNull(challenges.first { it.id == 4 }.estimatedMinutes)
    }

    @Test
    fun firstRequest_failsWhenSimulated_andRetrySucceeds() = runBlocking {
        val repository = ChallengeRepository(simulateFirstRequestFailure = true)

        try {
            repository.fetchDailyChallenges()
            fail("The first request should have failed")
        } catch (expected: IOException) {
            // Expected: this is what drives the Error state on Home.
        }

        assertTrue(repository.fetchDailyChallenges().isNotEmpty())
    }

    @Test
    fun duelResultRoute_survivesSerializationRoundTrip() = runBlocking {
        val challenge = ChallengeRepository(simulateFirstRequestFailure = false)
            .fetchDailyChallenges()
            .first()
        val route = DuelResultRoute(challenge)

        val encoded = Json.encodeToString(DuelResultRoute.serializer(), route)
        val decoded = Json.decodeFromString(DuelResultRoute.serializer(), encoded)

        assertEquals(route, decoded)
    }
}
