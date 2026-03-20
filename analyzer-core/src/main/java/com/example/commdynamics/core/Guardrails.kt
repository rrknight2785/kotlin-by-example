package com.example.commdynamics.core

object Guardrails {
    private val blockedDiagnosisTerms = listOf(
        "narcissist", "bipolar", "bpd", "borderline", "psychopath", "sociopath", "diagnosis", "liar"
    )

    fun sanitizeSummary(text: String): String {
        var output = text
        blockedDiagnosisTerms.forEach { term ->
            val regex = Regex("\\b${Regex.escape(term)}\\b", RegexOption.IGNORE_CASE)
            output = output.replace(regex, "[blocked-term]")
        }
        return output
    }

    fun confidenceBand(raw: Double): String = when {
        raw < 0.35 -> "low"
        raw < 0.7 -> "medium"
        else -> "high"
    }

    fun enforceNonDiagnosticLanguage(input: String): String {
        return input
            .replace(" is ", " may be ")
            .replace(" are ", " may be ")
            .replace(" means ", " can suggest ")
            .replace(" proves ", " may indicate ")
            .replace(" caused by ", " may reflect ")
    }

    fun apply(text: String): String = enforceNonDiagnosticLanguage(sanitizeSummary(text))
}
