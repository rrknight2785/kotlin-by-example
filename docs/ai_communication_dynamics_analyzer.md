# AI Communication Dynamics Analyzer (Android, On-Device)

## Product Goal
Build an **on-device SMS conversation analyzer** that detects communication dynamics and nuanced language shifts (for example, distinctions like `k` vs `K.`) without producing clinical or character diagnoses.

This system is designed to identify **patterns in language and interaction**, not to declare objective truth about a person.

---

## What It Should Analyze

### Message-level signals (Layer 1)
For each message, extract:
- sentiment
- emotional intensity
- certainty vs hedging
- directness vs vagueness
- accusation level
- vulnerability level
- control language
- bids for connection
- avoidance
- contradiction to prior messages
- coercive wording
- sarcasm probability
- urgency

### Conversation dynamics (Layer 2)
Across the thread, detect:
- initiator/chaser patterns
- delay behavior and response latency
- reciprocity imbalance
- escalation loops
- rupture/repair attempts
- circular arguments
- stonewalling
- idealization/devaluation swings
- reassurance-loop dependency
- topic switching under pressure
- boundary testing

### Interpretive summary (Layer 3)
Generate non-diagnostic conclusions such as:
- observed pattern
- likely internal state for each participant (framed as hypotheses)
- core tension in the exchange
- risk markers
- repair opportunities

Use probabilistic, non-absolute language.

---

## Explicit Safety Boundaries

The analyzer must **not** output:
- psychiatric diagnoses
- definitive judgments ("this person is lying")
- criminal/legal accusations
- certainty when confidence is low

Hard guardrails:
- no analysis of minors
- no outputs for stalking/harassment contexts
- language templates that enforce "pattern-like" phrasing (e.g., "may reflect", "can be experienced as")

---

## Input and Output Contract

## Input
Accepted data sources:
- pasted SMS thread text
- OCR from screenshot images
- exported chat logs
- optional metadata: timestamps, sender IDs, edit/delete markers

### Output (4 Panels)
1. **Conversation Snapshot**
   - tone of exchange
   - conflict level
   - emotional asymmetry
   - trust strain
   - resolution likelihood

2. **Under the Hood** (per participant)
   - emotional posture
   - communication strategy
   - hidden needs
   - blind spots
   - pressure points
   - likely fears driving behavior

3. **Pattern Timeline**
   - trigger
   - escalation
   - rupture
   - attempted repair
   - collapse/stabilization

4. **Reality Check**
   - not a diagnosis
   - not truth detection
   - confidence ranges and alternate interpretations

---

## Android-First Architecture (Local AI)

```text
Android App (Jetpack Compose)
  ├─ Data Ingestion
  │   ├─ SMS/Chat import parser
  │   ├─ Screenshot OCR (ML Kit)
  │   └─ Metadata normalizer
  ├─ Signal Engine
  │   ├─ Message Signal Extractor
  │   ├─ Conversation Dynamics Detector
  │   └─ Rule + Heuristic Layer
  ├─ Local Model Runtime
  │   ├─ TensorFlow Lite / ONNX Runtime Mobile
  │   ├─ Distilled classifier heads
  │   └─ Optional quantized LLM (GGUF via JNI-backed runtime)
  ├─ Interpretation Layer
  │   ├─ Prompt builder from structured features
  │   ├─ Guardrail middleware
  │   └─ Explanation formatter
  ├─ UI Layer (4 panel results)
  └─ Privacy & Security
      ├─ On-device encrypted store
      ├─ No cloud by default
      └─ Explicit consent + redaction controls
```

### Why hybrid (rules + ML + LLM)
- Rules preserve known interaction markers and safety constraints.
- Classifiers provide stable signal extraction.
- LLM provides nuanced language synthesis and alternate interpretations.
- Hybrid approach reduces hallucinated certainty.

---

## End-to-End Pipeline

### Step 1: Preprocessing
- identify speaker turns
- restore chronology
- normalize slang/typos while preserving expressive markers
- preserve punctuation intensity (`...`, `!!!`), casing, and short replies

### Step 2: Feature extraction
Extract:
- sentiment and valence
- emotion class + intensity
- intent/speech acts (request, accusation, apology, reassurance, distancing, threat-like language)
- linguistic features (pronouns, absolutes, negations, blame verbs, uncertainty tokens)
- contradiction markers and discourse shifts

### Step 3: Relational inference
Infer pattern-like indicators:
- pursuer/distancer behavior
- criticism-defensiveness-contempt-stonewalling cycle markers
- gaslighting-like phrasing patterns
- intermittent reinforcement patterns
- emotional labor imbalance

### Step 4: LLM interpretation
Input:
- raw text snippets
- extracted features
- confidence priors

Output:
- nuanced thread summary
- evidence-linked quotes
- confidence ranges
- alternate plausible interpretations

### Step 5: Guardrails
- diagnosis blocking
- certainty throttling for low-evidence states
- sensitive-use filtering (minors, stalking, harassment)
- phrase policy enforcing non-diagnostic wording

---

## "k" vs "K." Nuance Strategy

Small message differences should be scored with contextual features:
- punctuation emphasis (`K.` can indicate closure, irritation, or firmness)
- historical baseline for that sender
- preceding conflict level
- response latency
- follow-up behavior (repair vs withdrawal)

Avoid single-message overinterpretation by requiring:
- local context window (previous 5 to 10 turns)
- participant baseline comparison
- confidence downgrade if context is sparse

---

## Suggested On-Device Models

Use compact, quantized models for mobile constraints:
- DistilBERT/MiniLM classifiers for sentiment, emotion, intent
- lightweight token classifiers for manipulation/coercion markers
- optional small quantized local LLM for summary writing

Model orchestration guidance:
- run deterministic feature extractors first
- execute model heads in parallel where possible
- cache per-message features
- defer full interpretive generation until user opens results

---

## Data Model (Kotlin)

```kotlin
data class MessageEvent(
    val id: String,
    val senderId: String,
    val timestampMs: Long,
    val rawText: String,
    val normalizedText: String,
    val tokens: List<String>,
    val punctuationProfile: PunctuationProfile,
    val latencyFromPreviousMs: Long?
)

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
    val coercion: Score,
    val sarcasmProbability: Score,
    val urgency: Score,
    val contradictions: List<String>
)

data class ConversationDynamics(
    val initiatorChaserPattern: Score,
    val reciprocityImbalance: Score,
    val escalationLoop: Score,
    val ruptureRepairCycle: Score,
    val circularArgument: Score,
    val stonewallingPattern: Score,
    val reassuranceDependency: Score,
    val boundaryTesting: Score
)
```

---

## UX Guidelines

- Show "evidence chips" for each conclusion (tap to open source message).
- Show confidence as range bands (e.g., low/medium/high), not fake precision.
- Include alternate reading section for ambiguous statements.
- Require user confirmation before analyzing sensitive conversations.
- Add "How this can be wrong" section to reduce over-reliance.

---

## Example Safe Output Style

Avoid:
> "Receiver is a covert narcissist."

Use:
> "The receiver repeatedly avoids direct accountability and reframes concerns as overreaction. This can feel controlling to the sender, whether intentional or not."

---

## Android Packaging Plan

1. Build as a standard Android app module (`app`) + analyzer engine module (`analyzer-core`).
2. Package local model assets in `app/src/main/ml/`.
3. Use WorkManager for heavy thread analysis tasks.
4. Persist only encrypted local artifacts (SQLCipher/EncryptedSharedPreferences).
5. Add opt-in export to JSON/PDF for user-owned reports.
6. Provide offline-first mode as default; require explicit opt-in for any cloud model fallback.

---

## Validation Strategy

- Unit tests for each feature extractor.
- Golden-thread tests with expected pattern outputs.
- Adversarial tests for sarcasm, short replies, and ambiguity.
- Safety tests verifying prohibited outputs are blocked.
- Calibration tests to ensure confidence tracks evidence quality.

---

## MVP Milestones

### Milestone 1
- message ingestion + normalization
- sentiment/emotion/intent baseline
- basic 4-panel UI shell

### Milestone 2
- dynamics detector (escalation, reciprocity, repair)
- evidence-linked explanations
- safety guardrail middleware

### Milestone 3
- local LLM interpretation + alternate interpretations
- calibration and confidence tuning
- release packaging and performance hardening for mid-range Android devices
