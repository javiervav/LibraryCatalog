---
name: adr-template
description: Format, statuses and index for Architecture Decision Records (ADRs). Use when creating, reviewing or updating an ADR or the ADR index in docs/architecture/.
---

# ADR template

File: docs/architecture/adr/ADR-NNN-short-title.md (NNN sequential, three digits).
Write the content in the language defined in CLAUDE.md; keep the headings as below.

    # ADR-NNN: Title
    - Status: Proposed | Accepted | Rejected | Superseded by ADR-XXX
    - Date: YYYY-MM-DD (date of the last status change)
    - Depends on: ADR-XXX (if any)

    ## Context
    The problem, constraints and why it is being decided now.

    ## Options considered
    ### Option A - name
    Pros / Cons / Impact on other decisions
    ### Option B - name
    ...

    ## Decision
    Empty while Proposed. Then: the chosen option and why.

    ## Consequences
    Benefits, costs accepted and follow-ups.

    ## Sources
    Source, version verified and date checked for every external fact.

## Rules
- One decision per ADR.
- Proposed -> Accepted only after explicit user confirmation.
- Never edit an Accepted ADR, except its status line when a new ADR supersedes it.
- A changed decision means a new ADR that supersedes the old one.

## Index (docs/architecture/README.md)
A table with columns: ADR, Title, Status, Date, Depends on. Keep it updated on
every status change.
