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

## Workflow
product spec -> designer -> architect -> developer -> reviewer

## Rules
- Human in the loop: no architectural decision is closed without explicit user approval.
  An ADR becomes Accepted, and a design Approved, only after the user confirms.
- If anything is ambiguous or conflicts with an ADR, stop and write it in
  docs/open-questions.md as: "- [date] [role] question - status (open | resolved:
  resolution, date)". Do not improvise.
- Language: documents and ADRs in Spanish; code, identifiers and comments in English.
- Git: one branch per feature, local commits only. Never push or merge.
- Testing: unit tests only for now; UI tests are a later phase.
- Done means: it compiles with ./gradlew and unit tests pass.
