# ADR-0009: Model proposals require explicit user confirmation

## Status

Accepted

Date: 2026-12-01

## Context

言语 now has a bounded tool loop. Read-only time and weather lookups can run
automatically, but a reminder changes durable local state and produces a future
system notification. Letting the model call the reminder store directly would
make prompt injection, time mistakes, or ambiguous wording capable of creating
unwanted actions.

The app already has a deterministic, encrypted reminder store and scheduler.
The missing boundary is a typed handoff from model proposal to explicit user
confirmation.

## Decision

Add `propose_reminder` as a non-effectful tool that returns a typed
`CreateReminder` proposal.

```text
user explicitly asks for a reminder
-> model reads current time context
-> model calls propose_reminder
-> app validates and exposes a typed proposal
-> chat UI shows message, local date/time, confirm and dismiss
-> user confirms
-> existing encrypted reminder coordinator creates and schedules the rule
```

Execution rules:

- the proposal tool cannot access the reminder store or AlarmManager;
- reminder text is limited to 120 characters;
- the trigger must include an explicit UTC offset and be 1 minute to 1 year away;
- the assistant prompt and tool result must say that nothing is scheduled yet;
- the confirmation card is the only path from proposal to side effect;
- the proposal ID is reused as the reminder ID for idempotent confirmation;
- the proposing role name is carried into the encrypted reminder so later role
  switches do not change the notification author;
- notification permission is checked before confirmation;
- unknown, expired, or malformed proposals cannot be executed.

## Consequences

### Positive

- The model can support natural language without gaining direct device control.
- Users see the exact text and local trigger time before acting.
- Double taps and retry do not create duplicate reminders.
- Existing encryption, rollback, alarm, restart, and cancellation behavior is reused.

### Negative

- Every model-created reminder requires one extra tap.
- The proposal can become invalid if the user waits past its trigger time.
- Pending proposals are currently kept in the chat runtime, like other in-flight
  generation state. A process death discards the proposal instead of leaving a
  stale action that might be confirmed much later.

### Neutral

- This contract is specific to reminders for now. Calendar writes, messages,
  purchases, file edits, and phone control require separate reviewed tools.

## Alternatives Considered

### Let the model create reminders directly

Rejected. Prompt instructions cannot make model-selected time and wording
sufficiently trustworthy for a durable side effect.

### Keep only manual reminder entry

Retained as a safe fallback, but it fails the product goal of natural language
interaction and hides the existing bounded agent runtime from users.

### Persist pending proposals indefinitely

Deferred. A stale proposal needs expiry, recovery UX, and a privacy model for
the stored text. The first version fails closed by dropping it on process exit.
