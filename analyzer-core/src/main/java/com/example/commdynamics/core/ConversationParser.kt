package com.example.commdynamics.core

object ConversationParser {
    fun parseThread(input: String): List<MessageEvent> {
        var counter = 0L
        return input
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val parts = line.split(":", limit = 2)
                if (parts.size != 2) {
                    null
                } else {
                    counter += 1
                    MessageEvent(
                        id = counter.toString(),
                        senderId = parts[0].trim().ifEmpty { "Unknown" },
                        timestampMs = counter,
                        rawText = parts[1].trim()
                    )
                }
            }
            .toList()
    }
}
