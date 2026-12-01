# ADR-0005: Separate companion, conversation, and memory ownership

## Status

Accepted

Date: 2026-12-01

## Context

The current app has one active profile in SharedPreferences and hard-codes a
single default conversation. Conversations and long-term memories already carry
a `companionId`, but there is no persisted companion directory and the two uses
of `MemoryScope` are conflated:

- what a memory is about (`USER`, `COMPANION`, `RELATIONSHIP`);
- who is allowed to retrieve it (`GLOBAL`, one companion, or one conversation).

This will fail when users create multiple characters or several windows for the
same character. It also risks leaking private relationship memories between
characters.

## Decision

Use explicit ownership:

```text
User
├── global interaction profile
├── companion
│   ├── private long-term memories
│   └── conversations
│       ├── messages
│       └── short-term summaries
└── legacy/default data
```

Persist companions in the encrypted Room database. A conversation belongs to
one companion. Long-term memories retain the existing semantic `scope` and gain
separate `ownerType` and `ownerId` fields.

Default sharing policy:

- explicit normal preferences and boundaries may be shared as user interaction
  rules;
- relationship preferences, facts, plans, events, and sensitive information stay
  private to the source companion;
- summaries and recent messages stay private to one conversation;
- users can inspect and delete every memory.

The existing companion ID and default conversation ID remain stable so current
installations can upgrade without losing data.

## Consequences

### Positive

- Multiple characters and windows have a coherent data model.
- Private relationship memories do not leak through a new character.
- Memory sharing is explicit and inspectable.
- Existing encrypted data can be migrated in place.

### Negative

- Profile storage moves from a small preference file to Room.
- Memory queries must include private and explicitly shared rows.
- Deleting a companion or conversation needs carefully defined retention rules.

### Neutral

- One companion and several conversations are both first-class.
- Cross-character sharing is a policy decision, not a database shortcut.

## Alternatives Considered

### Keep all memory under one user profile

Rejected. It would make every character know private relationship details and
would make corrections difficult.

### Store all memory under each conversation

Rejected. Long-term continuity would disappear whenever the user opened a new
window.

### Store memory in unstructured files

Rejected. Atomic corrections, source evidence, expiry, and deletion require
transactional relational storage.
