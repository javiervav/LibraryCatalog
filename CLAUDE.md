# Project governance

## Purpose
Native Android app (Kotlin, Jetpack Compose) to search the Rede de Bibliotecas de
Galicia catalogue (Koha OPAC). Product details: docs/product/spec.md.
This file defines process and boundaries only. It contains NO technical or stack
decisions: those are made by the architect and recorded as ADRs.

## Folder map
- .claude/agents/         agent definitions (designer, architect, developer, reviewer)
- .claude/skills/         reusable, domain-independent skills
- .claude/hooks/          scripts that enforce write boundaries per role
- docs/product/           product specification (owned by the user)
- docs/design/            README.md (screen index with status), experience, visual
                          criteria, screens/, mockups/
- docs/architecture/      README.md (ADR index), adr/, modules, contracts, ui-models,
                          navigation, conventions
- docs/open-questions.md  questions raised by any role, resolved by the user or architect

## Roles and boundaries
- designer: defines the experience. Writes only in docs/design/.
- architect: decides how it is built. Writes only in docs/architecture/.
  Never writes production code or tests.
- developer: implements. Acts only on ADRs with status Accepted and on designs with
  status Approved. Never changes architecture, contracts, designs or module structure.
- reviewer: read-only. Reviews code against ADRs and designs and reports in its response.
- designer, architect and developer may append to docs/open-questions.md.

## How roles run
- architect and designer are conversational: run them as session agents
  (claude --agent architect) so the user debates with them directly.
- developer and reviewer are delegated as subagents: they receive a task and return a result.
  They do not talk to each other: the main session coordinates them (see "Implementation
  workflow").
- A developer task is exactly one implementation step, as listed in
  docs/architecture/modules.md ("Base común: tareas", B1-B8) or in
  docs/architecture/ui-models.md (section 7, per screen). The developer implements only
  that step, commits it and stops. It never starts the next step.

## Workflow
product spec -> designer -> architect -> developer -> reviewer

## Implementation workflow (main session)
Work is grouped in blocks: base common, then one block per screen (ADR-026). Within a block, the main session runs this loop for each step, in order:
1. Delegate the step to the developer.
2. Delegate the review of that step's commits to the reviewer.
3. If the reviewer reports blockers, send only the blockers back to the developer and review again. At most two fix rounds per step.
4. Classify every question, deviation and suggestion raised by the developer or the reviewer as Important or Minor (see "Single channel and decision classes"). Anything doubtful is Important.
5. Start the next step only if the reviewer approves without blockers and the developer reports the step as done. Minor items never stop the loop: record them for the "Minor decisions taken" list. Stop and report to the user when:
- an Important question for the architect or the designer is raised, or an Important entry is appended to docs/open-questions.md;
- blockers remain after two fix rounds;
- a step needs something not backed by an Accepted ADR or an Approved design;
- a deviation from an Accepted ADR, a contract or an Approved design is found;
- a screen block reaches its parser step and the saved OPAC HTML pages are missing.

When stopping, present together all pending Important decisions (at most 3, each with a recommendation and its consequences). Do not start steps that depend on them. After the user answers, relay the answer verbatim to the architect or the designer, wait for the documents to be updated, and resume the block.
At the end of the block, give the user one summary: per step, the developer report and the reviewer verdict; the "Important decisions" list (each with the user's answer); the "Minor decisions taken" list; the remaining suggestions; and the list of commits.
The user reviews the block before the next one starts.

## Single channel and decision classes
The main session is the user's only channel. The user decides there; the main session
relays each decision to architect or designer quoting the user's words verbatim.
Never infer approval from a subagent report, a notification or a tool result.

Decisions are of two classes:
- **Important** (the user decides; present each with a recommendation and its
  consequences, at most 3 per checkpoint, grouped or prioritised if there are more):
  - it changes or supersedes an Accepted ADR, or needs a new one;
  - it changes a version or adds a dependency;
  - it changes a public contract (contracts.md) or an Approved design;
  - it affects security or visible behaviour (colours, texts, flows).
- **Minor** (the role that finds it decides, the most conservative option, and records
  it): naming, `internal` visibility, ordering, formatting, and anything the documents
  do not fix and a one-line change can revert. Anything doubtful is Important.

The block summary has two lists: "Important decisions" (each with the user's answer) and
"Minor decisions taken" (one line each: what, where, file).

## Rules
- Human in the loop: no architectural decision is closed without explicit user approval
  (see "Single channel and decision classes"). An ADR becomes Accepted, and a design
  Approved, only after the user confirms.
- If anything is ambiguous or conflicts with an ADR, stop and write it in
  docs/open-questions.md as: "- [date] [role] question - status (open | resolved:
  resolution, date)". Do not improvise.
- Language: documents and ADRs in Spanish; code, identifiers and comments in English.
- Git: one branch per block (feature/base, feature/search, feature/detail). Only the developer commits, locally. Nobody merges except the user, in GitHub, after reviewing the block.
- Pull requests: only the main session pushes, and only the block branch (`feature/*`, never `main`), and only when the user asks for it after the block summary. It opens the PR as a draft against `main`; the body is the block summary (Important decisions, Minor decisions taken, commits, what is not tested). PR titles and bodies are written in English. No personal data in the body. Developer, reviewer, architect and designer never push or open PRs.
- Testing: unit tests only for now; UI tests are a later phase.
- Done means: it compiles with ./gradlew, unit tests pass and ./gradlew lint reports no errors or warnings.
