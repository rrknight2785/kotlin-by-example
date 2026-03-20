# Communication Dynamics Analyzer Prototype (Kotlin)

This is a **first working engine scaffold** for the AI communication dynamics analyzer you requested.

## What is implemented

- Message-level heuristic signal extraction:
  - sentiment, intensity, certainty, directness
  - accusation, vulnerability, control language
  - connection bids, avoidance, coercion, sarcasm, urgency
- Conversation-level dynamics:
  - reciprocity imbalance
  - escalation trend
  - stonewalling markers
  - reassurance dependency
  - boundary-testing markers
- Interpretive report model:
  - snapshot panel
  - participant profiles
  - pattern timeline
  - reality-check panel
- Guardrails:
  - diagnosis-term blocking
  - confidence banding
  - non-diagnostic wording softening

## File map

- `src/main/kotlin/com/example/commdynamics/Models.kt`
- `src/main/kotlin/com/example/commdynamics/Analyzer.kt`
- `src/main/kotlin/com/example/commdynamics/Guardrails.kt`
- `src/main/kotlin/com/example/commdynamics/Demo.kt`

## Android integration path

Use this module as the seed for `analyzer-core` in Android:

1. Move package into an Android/Kotlin module.
2. Replace heuristics incrementally with model heads (TFLite/ONNX).
3. Keep guardrails in-process before any UI rendering.
4. Feed report output into a 4-panel Compose UI.

## Notes

- This is intentionally non-diagnostic and evidence-linked.
- It is local-friendly and designed for incremental hardening.
- It does not claim clinical certainty.
