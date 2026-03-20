package com.example.commdynamics

object Guardrails {
    private val blockedDiagnosisTerms = listOf(
        "narcissist", "bipolar", "bpd", "psychopath", "sociopath", "diagnosis"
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

    fun enforceNonDiagnosticLanguage(s: String): String {
        return s
            .replace(" is ", " may be ")
            .replace(" caused by ", " may reflect ")
            .replace(" means ", " can suggest ")
    }
}
