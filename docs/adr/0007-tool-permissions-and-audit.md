# ADR-0007: Make tool effects, permissions, and audit explicit

## Status

Accepted

Date: 2026-12-01

## Context

A companion that can read notifications, search the web, or create reminders can
accidentally expose private text, take an unwanted action, or claim an action was
completed when it was not. Prompt instructions alone cannot guarantee these
boundaries.

## Decision

Every tool declaration contains:

- a stable ID and typed JSON input schema;
- an effect class: `READ_ONLY` or `SIDE_EFFECT`;
- its permission class;
- timeout and retry policy;
- whether it can be retried idempotently;
- a result that distinguishes success, failure, and user cancellation.

Execution rules:

- `READ_ONLY` may run automatically only after the existing privacy policy
  permits the data source and query.
- `SIDE_EFFECT` always pauses for explicit confirmation.
- Removing or changing a schedule is `SIDE_EFFECT`.
- Search queries remain user-editable before external transmission.
- Tool observations carry source labels and TTL.
- Tool output is marked untrusted when it enters the prompt.
- Tool calls and results record metadata only; chat and memory bodies are not
  written to diagnostics.

The runtime is responsible for enforcing these rules. Provider adapters only
translate protocol messages.

## Consequences

### Positive

- A model mistake cannot directly create a reminder or expose a search query.
- Tool behavior can be audited by stable ID and effect.
- External content has an explicit trust boundary.

### Negative

- Some interactions require an extra confirmation step.
- Tool schemas and result mapping add implementation work.
- Side-effect retries need an idempotency key.

### Neutral

- Read-only tools can still fail quickly and fall back to ordinary conversation.

## Alternatives Considered

### Rely on model safety alignment

Rejected. Provider policies vary and cannot understand all local permissions.

### Allow any tool selected by the model

Rejected. It creates unacceptable privacy, cost, and action risk on a personal
phone.
