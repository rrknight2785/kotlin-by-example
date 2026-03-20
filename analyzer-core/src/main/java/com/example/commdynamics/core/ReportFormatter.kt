package com.example.commdynamics.core

object ReportFormatter {
    fun format(report: AnalysisReport): String {
        return buildString {
            appendLine("Conversation Snapshot")
            appendLine("- Tone: ${report.snapshot.tone}")
            appendLine("- Conflict: ${report.snapshot.conflictLevel}")
            appendLine("- Emotional asymmetry: ${report.snapshot.emotionalAsymmetry}")
            appendLine("- Trust strain: ${report.snapshot.trustStrain}")
            appendLine("- Resolution likelihood: ${report.snapshot.resolutionLikelihood}")
            appendLine()
            appendLine("Observed Pattern")
            appendLine(report.observedPattern)
            appendLine()
            appendLine("Core Tension")
            appendLine(report.coreTension)
            appendLine()
            appendLine("Repair Opportunity")
            appendLine(report.repairOpportunity)
            appendLine()
            appendLine("Under the Hood")
            report.profiles.forEach { profile ->
                appendLine("- ${profile.senderId}: ${profile.emotionalPosture}; ${profile.communicationStrategy}")
                appendLine("  Hidden needs: ${profile.hiddenNeeds.joinToString()}")
                appendLine("  Blind spots: ${profile.blindSpots.joinToString()}")
                appendLine("  Pressure points: ${profile.pressurePoints.joinToString()}")
                appendLine("  Likely fears: ${profile.likelyFears.joinToString()}")
            }
            appendLine()
            appendLine("Pattern Timeline")
            report.timeline.forEach { event ->
                appendLine("- ${event.stage}: ${event.description} [${event.messageIds.joinToString()}]")
            }
            appendLine()
            appendLine("Reality Check")
            report.realityCheck.notes.forEach { appendLine("- $it") }
            appendLine("- Confidence: ${report.realityCheck.confidenceBand}")
            report.realityCheck.alternateInterpretations.forEach { appendLine("- Alternate: $it") }
        }
    }
}
