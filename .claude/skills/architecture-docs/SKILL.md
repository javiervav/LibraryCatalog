---
name: architecture-docs
description: Required structure of the architecture documents in docs/architecture/ (modules, contracts, ui-models, navigation, conventions). Use when writing or reviewing any of them.
---

# Architecture documents

Every document starts with "Derived from: ADR-XXX, ..." and is written in the language
defined in CLAUDE.md. Use the vocabulary the Accepted ADRs define (for example the
presentation pattern); do not assume one before an ADR exists.

- modules.md: module list (name, responsibility, depends on), a Mermaid dependency
  diagram, and the layer rules.
- contracts.md: for each contract, its purpose, the Kotlin signature in a code block,
  errors and edge cases, and the layer that owns it.
- ui-models.md: for each screen, the UiState and UiEvent as Kotlin signatures in code
  blocks, plus a link to the design document of the screen.
- navigation.md: a Mermaid graph, the routes with their arguments, back behaviour and
  links to the screen designs.
- conventions.md: a table with Rule, Rationale and ADR link, grouped by area. Remove
  or update a rule when its ADR is superseded.

Kotlin in these documents is specification inside Markdown code blocks, never .kt files.
