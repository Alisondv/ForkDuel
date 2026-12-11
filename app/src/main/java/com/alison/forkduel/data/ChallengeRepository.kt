package com.alison.forkduel.data

import com.alison.forkduel.ChallengeInfo
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import java.io.IOException

// Fake "remote" data source for the day's duels.
// There's no real backend: fetchDailyChallenges() waits a bit (to behave like
// a network call) and then decodes a hardcoded JSON string with
// kotlinx.serialization, exactly like it would decode a real HTTP response body.
class ChallengeRepository(
    // When true, the very first request fails with an IOException, so the
    // Error state (and its "Try again" button) can be seen and tested.
    // Every request after that succeeds.
    private val simulateFirstRequestFailure: Boolean = true
) {

    private var requestCount = 0

    // Lenient parsing settings: ignore fields this app version doesn't know about,
    // which is what you'd want from a real API that can grow over time.
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchDailyChallenges(): List<ChallengeInfo> {
        requestCount++
        delay(SIMULATED_NETWORK_DELAY_MS)

        if (simulateFirstRequestFailure && requestCount == 1) {
            throw IOException("Simulated network failure")
        }

        return json.decodeFromString<List<ChallengeInfo>>(MOCK_CHALLENGES_JSON)
    }

    private companion object {
        const val SIMULATED_NETWORK_DELAY_MS = 1_500L
    }
}

// Mocked response body. Some challenges intentionally omit `difficulty`
// and/or `estimatedMinutes` (or set them to null) to exercise the nullable fields.
private const val MOCK_CHALLENGES_JSON = """
[
  {
    "id": 1,
    "title": "Reverse a string",
    "opponentUsername": "@octocat-dev",
    "difficulty": "Easy",
    "estimatedMinutes": 5,
    "mySolution": {
      "code": "fun solve(s: String): String {\n    return s.reversed()\n}",
      "executionTimeMs": 1.2,
      "complexity": "O(n)"
    },
    "opponentSolution": {
      "code": "fun solve(s: String): String {\n    var result = \"\"\n    for (c in s) {\n        result = c + result\n    }\n    return result\n}",
      "executionTimeMs": 3.8,
      "complexity": "O(n²)"
    },
    "opponentAttributes": { "logic": 74, "speed": 88, "accuracy": 61, "consistency": 82, "reading": 70 },
    "rankingDelta": 4
  },
  {
    "id": 2,
    "title": "Two sum",
    "opponentUsername": "@hubot-ninja",
    "difficulty": "Medium",
    "estimatedMinutes": 15,
    "mySolution": {
      "code": "fun twoSum(nums: IntArray, target: Int): IntArray {\n    val seen = HashMap<Int, Int>()\n    for ((index, value) in nums.withIndex()) {\n        val match = seen[target - value]\n        if (match != null) return intArrayOf(match, index)\n        seen[value] = index\n    }\n    return intArrayOf()\n}",
      "executionTimeMs": 2.1,
      "complexity": "O(n)"
    },
    "opponentSolution": {
      "code": "fun twoSum(nums: IntArray, target: Int): IntArray {\n    for (i in nums.indices) {\n        for (j in i + 1 until nums.size) {\n            if (nums[i] + nums[j] == target) return intArrayOf(i, j)\n        }\n    }\n    return intArrayOf()\n}",
      "executionTimeMs": 9.6,
      "complexity": "O(n²)"
    },
    "opponentAttributes": { "logic": 81, "speed": 69, "accuracy": 77, "consistency": 73, "reading": 85 },
    "rankingDelta": 6
  },
  {
    "id": 3,
    "title": "Valid parentheses",
    "opponentUsername": "@mona-lisa",
    "difficulty": null,
    "estimatedMinutes": 10,
    "mySolution": {
      "code": "fun isValid(s: String): Boolean {\n    val stack = ArrayDeque<Char>()\n    val pairs = mapOf(')' to '(', ']' to '[', '}' to '{')\n    for (c in s) {\n        if (c in pairs.values) stack.addLast(c)\n        else if (stack.removeLastOrNull() != pairs[c]) return false\n    }\n    return stack.isEmpty()\n}",
      "executionTimeMs": 0.9,
      "complexity": "O(n)"
    },
    "opponentSolution": {
      "code": "fun isValid(s: String): Boolean {\n    val stack = CharArray(s.length)\n    var top = 0\n    for (c in s) {\n        when (c) {\n            '(', '[', '{' -> stack[top++] = c\n            else -> if (top == 0 || !matches(stack[--top], c)) return false\n        }\n    }\n    return top == 0\n}",
      "executionTimeMs": 0.7,
      "complexity": "O(n)"
    },
    "opponentAttributes": { "logic": 90, "speed": 93, "accuracy": 88, "consistency": 79, "reading": 66 },
    "rankingDelta": -2
  },
  {
    "id": 4,
    "title": "FizzBuzz",
    "opponentUsername": "@devin-codes",
    "difficulty": "Easy",
    "mySolution": {
      "code": "fun fizzBuzz(n: Int): List<String> =\n    (1..n).map {\n        when {\n            it % 15 == 0 -> \"FizzBuzz\"\n            it % 3 == 0 -> \"Fizz\"\n            it % 5 == 0 -> \"Buzz\"\n            else -> it.toString()\n        }\n    }",
      "executionTimeMs": 0.4,
      "complexity": "O(n)"
    },
    "opponentSolution": {
      "code": "fun fizzBuzz(n: Int): List<String> {\n    val result = mutableListOf<String>()\n    for (i in 1..n) {\n        var text = \"\"\n        if (i % 3 == 0) text += \"Fizz\"\n        if (i % 5 == 0) text += \"Buzz\"\n        result.add(text.ifEmpty { i.toString() })\n    }\n    return result\n}",
      "executionTimeMs": 0.5,
      "complexity": "O(n)"
    },
    "opponentAttributes": { "logic": 65, "speed": 71, "accuracy": 80, "consistency": 90, "reading": 74 },
    "rankingDelta": 1
  },
  {
    "id": 5,
    "title": "Merge intervals",
    "opponentUsername": "@linus-fork",
    "difficulty": "Hard",
    "estimatedMinutes": 25,
    "mySolution": {
      "code": "fun merge(intervals: List<IntRange>): List<IntRange> {\n    val merged = mutableListOf<IntRange>()\n    for (range in intervals.sortedBy { it.first }) {\n        val last = merged.lastOrNull()\n        if (last != null && range.first <= last.last) {\n            merged[merged.lastIndex] = last.first..maxOf(last.last, range.last)\n        } else merged.add(range)\n    }\n    return merged\n}",
      "executionTimeMs": 4.3,
      "complexity": "O(n log n)"
    },
    "opponentSolution": {
      "code": "fun merge(intervals: List<IntRange>): List<IntRange> {\n    var current = intervals\n    var changed = true\n    while (changed) {\n        changed = false\n        current = mergeAnyOverlappingPair(current) { changed = true }\n    }\n    return current\n}",
      "executionTimeMs": 12.7,
      "complexity": "O(n²)"
    },
    "opponentAttributes": { "logic": 84, "speed": 58, "accuracy": 72, "consistency": 68, "reading": 91 },
    "rankingDelta": 8
  }
]
"""
