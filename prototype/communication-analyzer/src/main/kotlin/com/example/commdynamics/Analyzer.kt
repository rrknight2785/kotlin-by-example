package com.example.commdynamics

class CommunicationDynamicsAnalyzer {

    fun analyze(messages: List<MessageEvent>): AnalysisReport {
        val ordered = messages.sortedBy { it.timestampMs }
        val perMessage = ordered.associate { it.id to extractMessageSignals(it, ordered) }
        val dynamics = inferDynamics(ordered, perMessage)
        val profiles = buildProfiles(ordered, perMessage)
        val snapshot = buildSnapshot(dynamics)
        val timeline = buildTimeline(ordered, perMessage)
        val reality = buildRealityCheck(dynamics)

        return AnalysisReport(
            snapshot = snapshot,
            profiles = profiles,
            timeline = timeline,
            realityCheck = reality,
            messageSignals = perMessage,
            dynamics = dynamics
        )
    }

    private fun extractMessageSignals(message: MessageEvent, context: List<MessageEvent>): MessageSignals {
        val text = message.rawText.trim()
        val lower = text.lowercase()

        fun containsAny(words: List<String>) = words.any { lower.contains(it) }
        fun ratio(words: List<String>): Double = words.count { lower.contains(it) }.toDouble() / words.size.coerceAtLeast(1)

        val accusationTerms = listOf("you always", "you never", "your fault", "blame", "lied")
        val vulnerabilityTerms = listOf("i feel", "i'm scared", "i'm hurt", "i need", "i'm worried")
        val controlTerms = listOf("must", "should", "do it now", "prove", "if you cared")
        val connectionTerms = listOf("can we talk", "i miss", "please", "help me understand", "i want to fix")
        val avoidanceTerms = listOf("k", "fine", "whatever", "nvm", "leave it")
        val coerciveTerms = listOf("or else", "last chance", "if you loved me", "you owe me")

        val exclamations = text.count { it == '!' }
        val questions = text.count { it == '?' }
        val capsRatio = text.count { it.isUpperCase() }.toDouble() / text.count { it.isLetter() }.coerceAtLeast(1)

        val sentiment = when {
            containsAny(listOf("thanks", "appreciate", "sorry", "understand")) -> 0.7
            containsAny(listOf("hate", "done", "leave", "angry")) -> 0.2
            else -> 0.5
        }

        val directness = when {
            questions > 0 || containsAny(listOf("i need", "can you", "please")) -> 0.75
            containsAny(avoidanceTerms) -> 0.25
            else -> 0.5
        }

        val certainty = when {
            containsAny(listOf("always", "never", "definitely", "obviously")) -> 0.85
            containsAny(listOf("maybe", "perhaps", "i guess", "not sure")) -> 0.3
            else -> 0.55
        }

        val urgency = ((exclamations * 0.2) + if (containsAny(listOf("now", "immediately", "urgent"))) 0.6 else 0.2)
            .coerceIn(0.0, 1.0)

        val sarcasm = (if (containsAny(listOf("sure", "right", "wow")) && exclamations == 0) 0.6 else 0.25)
            .coerceIn(0.0, 1.0)

        val evidence = buildList {
            if (containsAny(accusationTerms)) add("Contains blame/accusation phrasing")
            if (containsAny(vulnerabilityTerms)) add("Contains vulnerability statement")
            if (containsAny(controlTerms)) add("Contains control-leaning phrasing")
            if (containsAny(connectionTerms)) add("Contains bid for connection")
            if (containsAny(avoidanceTerms)) add("Contains short/avoidant closure phrase")
            if (text == "K." || text == "k" || text == "K") add("Short response nuance candidate")
            if (capsRatio > 0.4) add("High uppercase ratio")
        }

        return MessageSignals(
            sentiment = Score(sentiment, 0.65),
            emotionalIntensity = Score(((exclamations * 0.15) + capsRatio + ratio(listOf("angry", "hurt", "done"))).coerceIn(0.0, 1.0), 0.6),
            certainty = Score(certainty, 0.6),
            directness = Score(directness, 0.62),
            accusation = Score(ratio(accusationTerms).coerceIn(0.0, 1.0), 0.67),
            vulnerability = Score(ratio(vulnerabilityTerms).coerceIn(0.0, 1.0), 0.67),
            controlLanguage = Score(ratio(controlTerms).coerceIn(0.0, 1.0), 0.65),
            connectionBid = Score(ratio(connectionTerms).coerceIn(0.0, 1.0), 0.67),
            avoidance = Score(if (containsAny(avoidanceTerms)) 0.75 else 0.2, 0.58),
            coercion = Score(ratio(coerciveTerms).coerceIn(0.0, 1.0), 0.7),
            sarcasmProbability = Score(sarcasm, 0.45),
            urgency = Score(urgency, 0.61),
            evidence = evidence
        )
    }

    private fun inferDynamics(messages: List<MessageEvent>, perMessage: Map<String, MessageSignals>): Dynamics {
        val bySender = messages.groupBy { it.senderId }
        val senderCounts = bySender.mapValues { it.value.size }
        val maxCount = senderCounts.maxByOrNull { it.value }?.value?.toDouble() ?: 1.0
        val minCount = senderCounts.minByOrNull { it.value }?.value?.toDouble() ?: 1.0
        val reciprocityImbalance = ((maxCount - minCount) / maxCount).coerceIn(0.0, 1.0)

        val escalation = messages.windowed(2).count { (a, b) ->
            (perMessage[a.id]?.emotionalIntensity?.value ?: 0.0) < (perMessage[b.id]?.emotionalIntensity?.value ?: 0.0)
        }.toDouble() / (messages.size - 1).coerceAtLeast(1)

        val stonewall = messages.count { m ->
            val sig = perMessage[m.id] ?: return@count false
            sig.avoidance.value > 0.7 && m.rawText.length <= 3
        }.toDouble() / messages.size.coerceAtLeast(1)

        val reassurance = messages.count { m ->
            m.rawText.lowercase().contains("do you still") || m.rawText.lowercase().contains("are we ok")
        }.toDouble() / messages.size.coerceAtLeast(1)

        val boundary = messages.count { m ->
            val t = m.rawText.lowercase()
            t.contains("i said no") || t.contains("stop") || t.contains("don't push")
        }.toDouble() / messages.size.coerceAtLeast(1)

        val evidence = mutableListOf<String>()
        if (reciprocityImbalance > 0.35) evidence += "Noticeable message volume imbalance"
        if (escalation > 0.55) evidence += "Rising emotional intensity across turns"
        if (stonewall > 0.2) evidence += "Repeated short avoidant responses"
        if (reassurance > 0.15) evidence += "Frequent reassurance-seeking"
        if (boundary > 0.1) evidence += "Boundary defense phrases detected"

        return Dynamics(
            initiatorChaser = Score(reciprocityImbalance, 0.58),
            reciprocityImbalance = Score(reciprocityImbalance, 0.73),
            escalationLoop = Score(escalation, 0.66),
            ruptureRepair = Score((1.0 - stonewall) * 0.5, 0.4),
            circularArgument = Score(escalation * 0.7, 0.43),
            stonewalling = Score(stonewall, 0.64),
            reassuranceDependency = Score(reassurance, 0.57),
            boundaryTesting = Score(boundary, 0.62),
            evidence = evidence
        )
    }

    private fun buildProfiles(
        messages: List<MessageEvent>,
        perMessage: Map<String, MessageSignals>
    ): List<ParticipantProfile> {
        return messages.groupBy { it.senderId }.map { (sender, msgs) ->
            val avgDirectness = msgs.map { perMessage[it.id]?.directness?.value ?: 0.5 }.average()
            val avgVulnerability = msgs.map { perMessage[it.id]?.vulnerability?.value ?: 0.0 }.average()
            val avgControl = msgs.map { perMessage[it.id]?.controlLanguage?.value ?: 0.0 }.average()

            ParticipantProfile(
                senderId = sender,
                emotionalPosture = when {
                    avgVulnerability > 0.3 -> "anxious/reactive"
                    avgControl > 0.3 -> "defensive/controlling"
                    else -> "guarded/neutral"
                },
                communicationStrategy = when {
                    avgDirectness > 0.65 -> "direct pursuit"
                    avgDirectness < 0.35 -> "withdrawal/deflection"
                    else -> "mixed strategy"
                },
                hiddenNeeds = listOf("clarity", "stability").take(if (avgVulnerability > 0.2) 2 else 1),
                blindSpots = listOf("mind-reading risk", "overgeneralization risk"),
                pressurePoints = listOf("delayed replies", "ambiguous responses"),
                likelyFears = listOf("rejection", "loss of control").take(if (avgControl > 0.2) 2 else 1)
            )
        }
    }

    private fun buildSnapshot(dynamics: Dynamics): SnapshotPanel {
        val conflict = when {
            dynamics.escalationLoop.value > 0.6 -> "high"
            dynamics.escalationLoop.value > 0.35 -> "moderate"
            else -> "low"
        }
        return SnapshotPanel(
            tone = if (dynamics.stonewalling.value > 0.2) "strained/guarded" else "mixed",
            conflictLevel = conflict,
            emotionalAsymmetry = if (dynamics.reciprocityImbalance.value > 0.35) "elevated" else "limited",
            trustStrain = if (dynamics.boundaryTesting.value > 0.15) "present" else "unclear",
            resolutionLikelihood = if (dynamics.stonewalling.value < 0.25) "moderate" else "low"
        )
    }

    private fun buildTimeline(messages: List<MessageEvent>, perMessage: Map<String, MessageSignals>): List<TimelineEvent> {
        if (messages.isEmpty()) return emptyList()
        val first = messages.first()
        val maxIntensityMsg = messages.maxByOrNull { perMessage[it.id]?.emotionalIntensity?.value ?: 0.0 } ?: first
        val shortAvoidant = messages.filter {
            (perMessage[it.id]?.avoidance?.value ?: 0.0) > 0.7 && it.rawText.length <= 3
        }

        return listOf(
            TimelineEvent("trigger", "Initial pressure point appears", listOf(first.id)),
            TimelineEvent("escalation", "Emotional intensity increases", listOf(maxIntensityMsg.id)),
            TimelineEvent("rupture", "Avoidant or shutdown responses emerge", shortAvoidant.map { it.id }),
            TimelineEvent("repair_attempt", "Connection bids or clarifying asks appear", messages.filter {
                (perMessage[it.id]?.connectionBid?.value ?: 0.0) > 0.0
            }.map { it.id })
        )
    }

    private fun buildRealityCheck(dynamics: Dynamics): RealityCheck {
        val avg = listOf(
            dynamics.escalationLoop.confidence,
            dynamics.reciprocityImbalance.confidence,
            dynamics.stonewalling.confidence,
            dynamics.boundaryTesting.confidence
        ).average()

        return RealityCheck(
            notes = listOf(
                "Not a diagnosis.",
                "Not truth detection.",
                "Interpretation is based on language patterns and timing, not mind reading."
            ),
            confidenceBand = Guardrails.confidenceBand(avg),
            alternateInterpretations = listOf(
                "Short replies may indicate context constraints, not intentional withdrawal.",
                "High certainty language may reflect stress rather than manipulation intent."
            )
        )
    }
}
