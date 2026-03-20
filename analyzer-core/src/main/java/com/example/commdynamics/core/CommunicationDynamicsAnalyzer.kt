package com.example.commdynamics.core

import kotlin.math.abs

class CommunicationDynamicsAnalyzer {

    fun analyze(messages: List<MessageEvent>): AnalysisReport {
        val ordered = messages.sortedBy { it.timestampMs }
        val perMessage = ordered.associate { event ->
            event.id to extractMessageSignals(event, ordered)
        }
        val dynamics = inferDynamics(ordered, perMessage)
        val profiles = buildProfiles(ordered, perMessage)

        return AnalysisReport(
            observedPattern = buildObservedPattern(profiles, dynamics),
            coreTension = buildCoreTension(profiles),
            repairOpportunity = buildRepairOpportunity(dynamics),
            snapshot = buildSnapshot(dynamics),
            profiles = profiles,
            timeline = buildTimeline(ordered, perMessage),
            realityCheck = buildRealityCheck(dynamics),
            messageSignals = perMessage,
            dynamics = dynamics
        )
    }

    private fun extractMessageSignals(
        message: MessageEvent,
        context: List<MessageEvent>
    ): MessageSignals {
        val text = message.rawText.trim()
        val lower = text.lowercase()
        val previousMessage = context.takeWhile { it.id != message.id }.lastOrNull()?.rawText?.lowercase()

        fun containsAny(words: List<String>) = words.any { token -> lower.contains(token) }
        fun scoreFromMatches(words: List<String>, weight: Double = 1.0): Double {
            val matches = words.count { token -> lower.contains(token) }
            return (matches.toDouble() / words.size.coerceAtLeast(1)) * weight
        }

        val accusationTerms = listOf("you always", "you never", "your fault", "blame", "lied", "you did this")
        val vulnerabilityTerms = listOf("i feel", "i'm scared", "i am scared", "i'm hurt", "i need", "i'm worried", "i feel alone")
        val controlTerms = listOf("must", "should", "do it now", "prove", "if you cared", "answer me", "you need to")
        val connectionTerms = listOf("can we talk", "i miss", "please", "help me understand", "i want to fix", "are we ok", "can we reset")
        val avoidanceTerms = listOf("k", "fine", "whatever", "nvm", "leave it", "ok.", "k.")
        val coerciveTerms = listOf("or else", "last chance", "if you loved me", "you owe me", "after all i did")
        val hedgeTerms = listOf("maybe", "perhaps", "i guess", "not sure", "kind of")
        val certaintyTerms = listOf("always", "never", "definitely", "obviously", "clearly")
        val contradictionTerms = listOf("but", "actually", "that's not what happened", "i never said that")

        val exclamations = text.count { it == '!' }
        val questions = text.count { it == '?' }
        val periods = text.count { it == '.' }
        val uppercaseLetters = text.count { it.isUpperCase() }
        val letterCount = text.count { it.isLetter() }.coerceAtLeast(1)
        val capsRatio = uppercaseLetters.toDouble() / letterCount
        val shortReply = text.length <= 3

        val sentiment = when {
            containsAny(listOf("thanks", "appreciate", "sorry", "understand", "glad")) -> 0.72
            containsAny(listOf("hate", "done", "leave", "angry", "annoyed")) -> 0.2
            else -> 0.5
        }

        val directness = when {
            questions > 0 || containsAny(listOf("i need", "can you", "please", "i want")) -> 0.78
            containsAny(avoidanceTerms) -> 0.22
            else -> 0.5
        }

        val certainty = when {
            containsAny(certaintyTerms) -> 0.85
            containsAny(hedgeTerms) -> 0.28
            else -> 0.55
        }

        val urgency = ((exclamations * 0.18) + if (containsAny(listOf("now", "immediately", "urgent", "asap"))) 0.6 else 0.15)
            .coerceIn(0.0, 1.0)

        val sarcasm = when {
            containsAny(listOf("sure", "right", "wow", "cool")) && exclamations == 0 -> 0.62
            shortReply && periods > 0 -> 0.45
            else -> 0.2
        }

        val contradiction = when {
            containsAny(contradictionTerms) && previousMessage != null -> 0.65
            previousMessage != null && previousMessage.contains("ok") && lower.contains("not ok") -> 0.75
            else -> 0.1
        }

        val evidence = buildList {
            if (containsAny(accusationTerms)) add("Contains blame or accusation phrasing")
            if (containsAny(vulnerabilityTerms)) add("Contains vulnerability language")
            if (containsAny(controlTerms)) add("Contains control-leaning phrasing")
            if (containsAny(connectionTerms)) add("Contains bid for connection")
            if (containsAny(avoidanceTerms)) add("Contains avoidant closure phrase")
            if (containsAny(coerciveTerms)) add("Contains coercive wording")
            if (text == "K." || text == "k" || text == "K") add("Short-response nuance candidate")
            if (capsRatio > 0.4) add("High uppercase ratio")
            if (shortReply && periods > 0) add("Punctuation may increase firmness or shutdown tone")
        }

        return MessageSignals(
            sentiment = Score(sentiment, 0.66),
            emotionalIntensity = Score((exclamations * 0.14 + capsRatio + scoreFromMatches(listOf("angry", "hurt", "done", "seriously"))).coerceIn(0.0, 1.0), 0.63),
            certainty = Score(certainty, 0.61),
            directness = Score(directness, 0.63),
            accusation = Score(scoreFromMatches(accusationTerms).coerceIn(0.0, 1.0), 0.68),
            vulnerability = Score(scoreFromMatches(vulnerabilityTerms).coerceIn(0.0, 1.0), 0.69),
            controlLanguage = Score(scoreFromMatches(controlTerms).coerceIn(0.0, 1.0), 0.66),
            connectionBid = Score(scoreFromMatches(connectionTerms).coerceIn(0.0, 1.0), 0.69),
            avoidance = Score(if (containsAny(avoidanceTerms)) 0.78 else if (shortReply) 0.38 else 0.18, 0.6),
            contradiction = Score(contradiction, 0.52),
            coercion = Score(scoreFromMatches(coerciveTerms).coerceIn(0.0, 1.0), 0.71),
            sarcasmProbability = Score(sarcasm.coerceIn(0.0, 1.0), 0.48),
            urgency = Score(urgency, 0.62),
            evidence = evidence
        )
    }

    private fun inferDynamics(messages: List<MessageEvent>, perMessage: Map<String, MessageSignals>): Dynamics {
        if (messages.isEmpty()) {
            return Dynamics(
                initiatorChaser = Score(0.0, 0.0),
                delayImbalance = Score(0.0, 0.0),
                reciprocityImbalance = Score(0.0, 0.0),
                escalationLoop = Score(0.0, 0.0),
                ruptureRepair = Score(0.0, 0.0),
                circularArgument = Score(0.0, 0.0),
                stonewalling = Score(0.0, 0.0),
                reassuranceDependency = Score(0.0, 0.0),
                boundaryTesting = Score(0.0, 0.0),
                powerImbalance = Score(0.0, 0.0),
                evidence = emptyList()
            )
        }

        val bySender = messages.groupBy { it.senderId }
        val senderCounts = bySender.mapValues { (_, senderMessages) -> senderMessages.size }
        val maxCount = senderCounts.maxByOrNull { (_, count) -> count }?.value?.toDouble() ?: 1.0
        val minCount = senderCounts.minByOrNull { (_, count) -> count }?.value?.toDouble() ?: 1.0
        val reciprocityImbalance = ((maxCount - minCount) / maxCount).coerceIn(0.0, 1.0)

        val responseRuns = messages.zipWithNext().map { (first, second) ->
            second.timestampMs - first.timestampMs
        }
        val delayImbalance = if (responseRuns.isEmpty()) 0.0 else {
            val average = responseRuns.average()
            val maxDelay = responseRuns.maxOrNull()?.toDouble() ?: average
            ((maxDelay - average) / maxDelay.coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
        }

        val escalation = messages.zipWithNext().count { (first, second) ->
            (perMessage[first.id]?.emotionalIntensity?.value ?: 0.0) < (perMessage[second.id]?.emotionalIntensity?.value ?: 0.0)
        }.toDouble() / (messages.size - 1).coerceAtLeast(1)

        val stonewall = messages.count { message ->
            val signals = perMessage[message.id] ?: return@count false
            signals.avoidance.value > 0.7 && message.rawText.length <= 3
        }.toDouble() / messages.size.coerceAtLeast(1)

        val reassurance = messages.count { message ->
            val text = message.rawText.lowercase()
            text.contains("do you still") || text.contains("are we ok") || text.contains("please reassure")
        }.toDouble() / messages.size.coerceAtLeast(1)

        val boundary = messages.count { message ->
            val text = message.rawText.lowercase()
            text.contains("i said no") || text.contains("stop") || text.contains("don't push") || text.contains("i need space")
        }.toDouble() / messages.size.coerceAtLeast(1)

        val controlMean = perMessage.values.map { it.controlLanguage.value + it.coercion.value }.average() / 2.0
        val vulnerabilityGap = bySender.values
            .map { senderMessages -> senderMessages.map { perMessage[it.id]?.vulnerability?.value ?: 0.0 }.average() }
            .let { averages -> if (averages.size < 2) 0.0 else abs(averages.maxOrNull()!! - averages.minOrNull()!!) }
        val powerImbalance = (controlMean + vulnerabilityGap + reciprocityImbalance) / 3.0

        val evidence = buildList {
            if (reciprocityImbalance > 0.35) add("Noticeable message volume imbalance")
            if (delayImbalance > 0.4) add("Response timing is uneven")
            if (escalation > 0.55) add("Emotional intensity rises across turns")
            if (stonewall > 0.2) add("Repeated short avoidant responses")
            if (reassurance > 0.15) add("Frequent reassurance-seeking")
            if (boundary > 0.1) add("Boundary defense phrases detected")
            if (powerImbalance > 0.4) add("Power balance appears uneven")
        }

        return Dynamics(
            initiatorChaser = Score(reciprocityImbalance, 0.6),
            delayImbalance = Score(delayImbalance, 0.58),
            reciprocityImbalance = Score(reciprocityImbalance, 0.74),
            escalationLoop = Score(escalation, 0.67),
            ruptureRepair = Score((1.0 - stonewall + perMessage.values.map { it.connectionBid.value }.average()) / 2.0, 0.44),
            circularArgument = Score((escalation + perMessage.values.map { it.contradiction.value }.average()) / 2.0, 0.45),
            stonewalling = Score(stonewall, 0.65),
            reassuranceDependency = Score(reassurance, 0.58),
            boundaryTesting = Score(boundary, 0.63),
            powerImbalance = Score(powerImbalance.coerceIn(0.0, 1.0), 0.56),
            evidence = evidence
        )
    }

    private fun buildProfiles(messages: List<MessageEvent>, perMessage: Map<String, MessageSignals>): List<ParticipantProfile> {
        return messages.groupBy { it.senderId }.map { (senderId, senderMessages) ->
            val directness = senderMessages.map { perMessage[it.id]?.directness?.value ?: 0.5 }.average()
            val vulnerability = senderMessages.map { perMessage[it.id]?.vulnerability?.value ?: 0.0 }.average()
            val control = senderMessages.map { perMessage[it.id]?.controlLanguage?.value ?: 0.0 }.average()
            val avoidance = senderMessages.map { perMessage[it.id]?.avoidance?.value ?: 0.0 }.average()

            ParticipantProfile(
                senderId = senderId,
                emotionalPosture = when {
                    vulnerability > 0.28 -> "anxious/reactive"
                    control > 0.25 -> "defensive/control-preserving"
                    avoidance > 0.35 -> "guarded/withdrawing"
                    else -> "guarded/neutral"
                },
                communicationStrategy = when {
                    directness > 0.65 && vulnerability > avoidance -> "clarity-seeking pursuit"
                    avoidance > 0.35 -> "withdrawal/deflection"
                    control > 0.25 -> "pressure-and-control"
                    else -> "mixed strategy"
                },
                hiddenNeeds = buildList {
                    if (vulnerability > 0.2) add("clarity")
                    if (avoidance > 0.25) add("emotional safety")
                    if (control > 0.2) add("predictability")
                    if (isEmpty()) add("stability")
                },
                blindSpots = buildList {
                    if (directness > 0.65) add("may overpress for resolution")
                    if (avoidance > 0.35) add("may under-explain during tension")
                    if (control > 0.2) add("may frame requests as pressure")
                    if (isEmpty()) add("intent may be hard to read")
                },
                pressurePoints = listOf("delayed replies", "ambiguous responses", "rising certainty language"),
                likelyFears = buildList {
                    if (vulnerability > 0.2) add("rejection")
                    if (avoidance > 0.25 || control > 0.2) add("loss of control")
                    if (isEmpty()) add("misunderstanding")
                }
            )
        }
    }

    private fun buildObservedPattern(profiles: List<ParticipantProfile>, dynamics: Dynamics): String {
        val pursuing = profiles.maxByOrNull { it.communicationStrategy.contains("pursuit") }
        val withdrawing = profiles.firstOrNull { it.communicationStrategy.contains("withdrawal") }
        val base = when {
            pursuing != null && withdrawing != null -> "One participant presses for clarity while the other pulls back and reduces engagement."
            dynamics.stonewalling.value > 0.25 -> "The exchange shows shutdown responses during tension."
            dynamics.reassuranceDependency.value > 0.15 -> "The exchange shows repeated bids for reassurance and stabilization."
            else -> "The thread shows mixed pursuit, ambiguity, and attempts to regain footing."
        }
        return Guardrails.apply(base)
    }

    private fun buildCoreTension(profiles: List<ParticipantProfile>): String {
        val direct = profiles.firstOrNull { it.communicationStrategy.contains("clarity-seeking") }
        val avoidant = profiles.firstOrNull { it.communicationStrategy.contains("withdrawal") }
        val text = when {
            direct != null && avoidant != null -> "One side seeks safety through engagement and clarity, while the other seeks safety through distance and reduced exposure."
            else -> "The likely tension is between wanting certainty and wanting emotional space."
        }
        return Guardrails.apply(text)
    }

    private fun buildRepairOpportunity(dynamics: Dynamics): String {
        val text = when {
            dynamics.stonewalling.value > 0.25 -> "Use shorter statements, direct asks, and an explicit timeout agreement before re-engaging."
            dynamics.escalationLoop.value > 0.5 -> "Slow the pacing, reflect back what was heard, and avoid mind-reading claims."
            else -> "Name the goal of the conversation, ask one clear question at a time, and confirm understanding."
        }
        return Guardrails.apply(text)
    }

    private fun buildSnapshot(dynamics: Dynamics): SnapshotPanel {
        val conflictLevel = when {
            dynamics.escalationLoop.value > 0.6 -> "high"
            dynamics.escalationLoop.value > 0.35 -> "moderate"
            else -> "low"
        }
        return SnapshotPanel(
            tone = if (dynamics.stonewalling.value > 0.2) "strained/guarded" else "mixed but workable",
            conflictLevel = conflictLevel,
            emotionalAsymmetry = if (dynamics.reciprocityImbalance.value > 0.35 || dynamics.powerImbalance.value > 0.4) "elevated" else "limited",
            trustStrain = if (dynamics.boundaryTesting.value > 0.15 || dynamics.circularArgument.value > 0.4) "present" else "unclear",
            resolutionLikelihood = when {
                dynamics.stonewalling.value > 0.3 -> "low"
                dynamics.ruptureRepair.value > 0.5 -> "moderate"
                else -> "uncertain"
            }
        )
    }

    private fun buildTimeline(messages: List<MessageEvent>, perMessage: Map<String, MessageSignals>): List<TimelineEvent> {
        if (messages.isEmpty()) return emptyList()

        val trigger = messages.first()
        val escalation = messages.maxByOrNull { perMessage[it.id]?.emotionalIntensity?.value ?: 0.0 } ?: trigger
        val rupture = messages.filter { (perMessage[it.id]?.avoidance?.value ?: 0.0) > 0.7 && it.rawText.length <= 3 }
        val repair = messages.filter { (perMessage[it.id]?.connectionBid?.value ?: 0.0) > 0.0 }

        return listOf(
            TimelineEvent("trigger", "Initial pressure point or bid for clarity appears.", listOf(trigger.id)),
            TimelineEvent("escalation", "Emotional intensity increases or language becomes more absolute.", listOf(escalation.id)),
            TimelineEvent("rupture", "Shutdown, distancing, or terse replies emerge.", rupture.map { it.id }),
            TimelineEvent("repair_attempt", "At least one participant tries to reconnect or clarify.", repair.map { it.id })
        )
    }

    private fun buildRealityCheck(dynamics: Dynamics): RealityCheck {
        val averageConfidence = listOf(
            dynamics.reciprocityImbalance.confidence,
            dynamics.delayImbalance.confidence,
            dynamics.escalationLoop.confidence,
            dynamics.stonewalling.confidence,
            dynamics.powerImbalance.confidence
        ).average()

        return RealityCheck(
            notes = listOf(
                "Not a diagnosis.",
                "Not truth detection.",
                "This output is based on language patterns, pacing, and interaction structure, not mind reading.",
                "Short replies like 'k' or 'K.' are context-sensitive and may reflect timing or bandwidth, not only attitude."
            ),
            confidenceBand = Guardrails.confidenceBand(averageConfidence),
            alternateInterpretations = listOf(
                "Short replies may reflect distraction, fatigue, or device context instead of intentional withdrawal.",
                "High certainty or blunt wording may reflect stress rather than manipulation intent.",
                "Power imbalance indicators may reflect urgency, not dominance."
            )
        )
    }
}
