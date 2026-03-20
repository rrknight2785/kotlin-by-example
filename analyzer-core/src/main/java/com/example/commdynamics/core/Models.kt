package com.example.commdynamics.core

data class MessageEvent(
    val id: String,
    val senderId: String,
    val timestampMs: Long,
    val rawText: String
)

data class Score(val value: Double, val confidence: Double)

data class MessageSignals(
    val sentiment: Score,
    val emotionalIntensity: Score,
    val certainty: Score,
    val directness: Score,
    val accusation: Score,
    val vulnerability: Score,
    val controlLanguage: Score,
    val connectionBid: Score,
    val avoidance: Score,
    val contradiction: Score,
    val coercion: Score,
    val sarcasmProbability: Score,
    val urgency: Score,
    val evidence: List<String>
)

data class Dynamics(
    val initiatorChaser: Score,
    val delayImbalance: Score,
    val reciprocityImbalance: Score,
    val escalationLoop: Score,
    val ruptureRepair: Score,
    val circularArgument: Score,
    val stonewalling: Score,
    val reassuranceDependency: Score,
    val boundaryTesting: Score,
    val powerImbalance: Score,
    val evidence: List<String>
)

data class ParticipantProfile(
    val senderId: String,
    val emotionalPosture: String,
    val communicationStrategy: String,
    val hiddenNeeds: List<String>,
    val blindSpots: List<String>,
    val pressurePoints: List<String>,
    val likelyFears: List<String>
)

data class SnapshotPanel(
    val tone: String,
    val conflictLevel: String,
    val emotionalAsymmetry: String,
    val trustStrain: String,
    val resolutionLikelihood: String
)

data class TimelineEvent(
    val stage: String,
    val description: String,
    val messageIds: List<String>
)

data class RealityCheck(
    val notes: List<String>,
    val confidenceBand: String,
    val alternateInterpretations: List<String>
)

data class AnalysisReport(
    val observedPattern: String,
    val coreTension: String,
    val repairOpportunity: String,
    val snapshot: SnapshotPanel,
    val profiles: List<ParticipantProfile>,
    val timeline: List<TimelineEvent>,
    val realityCheck: RealityCheck,
    val messageSignals: Map<String, MessageSignals>,
    val dynamics: Dynamics
)
