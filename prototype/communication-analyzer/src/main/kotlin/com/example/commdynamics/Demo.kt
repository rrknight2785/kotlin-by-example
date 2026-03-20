package com.example.commdynamics

fun main() {
    val analyzer = CommunicationDynamicsAnalyzer()
    val thread = listOf(
        MessageEvent("1", "A", 1000, "Can we talk? I need clarity."),
        MessageEvent("2", "B", 2000, "k"),
        MessageEvent("3", "A", 3000, "That felt dismissive. Are we okay?"),
        MessageEvent("4", "B", 4500, "K."),
        MessageEvent("5", "A", 7000, "Please don't shut me out.")
    )

    val report = analyzer.analyze(thread)

    println("Conversation Snapshot")
    println(report.snapshot)
    println()
    println("Dynamics Evidence:")
    report.dynamics.evidence.forEach { println("- $it") }
    println()
    println("Reality Check")
    report.realityCheck.notes.forEach { println("- $it") }
    println("confidence: ${report.realityCheck.confidenceBand}")

    val summary = "Receiver is a narcissist and this means they are dangerous."
    println()
    println("Guardrail demo:")
    println(Guardrails.enforceNonDiagnosticLanguage(Guardrails.sanitizeSummary(summary)))
}
