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
4. Start the next step only if the reviewer approves without blockers and the developer reports the step as done. Stop immediately and report to the user if:
- the developer or the reviewer raises a question for the architect or the designer, or anything is appended to docs/open-questions.md;
- blockers remain after two fix rounds;
- a step needs something not backed by an Accepted ADR or an Approved design;
- a screen block reaches its parser step and the saved OPAC HTML pages are missing.

Never decide on deviations or suggestions: collect them for the user.
At the end of the block, give the user one summary: per step, the developer report and the reviewer verdict; all collected deviations and suggestions; and the list of commits.
The user reviews the block before the next one starts.

## Rules
- Human in the loop: no architectural decision is closed without explicit user approval.
  An ADR becomes Accepted, and a design Approved, only after the user confirms.
- If anything is ambiguous or conflicts with an ADR, stop and write it in
  docs/open-questions.md as: "- [date] [role] question - status (open | resolved:
  resolution, date)". Do not improvise.
- Language: documents and ADRs in Spanish; code, identifiers and comments in English.
- Git: one branch per block (feature/base, feature/search, feature/detail), local commits only. Never push or merge. The user merges after reviewing the block.
- Testing: unit tests only for now; UI tests are a later phase.
- Done means: it compiles with ./gradlew, unit tests pass and ./gradlew lint reports no errors or warnings.
