# ADR-0006: Use a bounded companion-agent runtime

## Status

Accepted

Date: 2026-12-01

## Context

言语 already supports streaming chat, memory retrieval, weather, notifications,
search, and reminders. These capabilities are currently selected by deterministic
application rules around a single model request. That is safe, but it is not a
general tool loop and cannot handle ambiguous requests that require one read-only
observation followed by a second model response.

The product should be a personal agent with a stable character interface, not an
unbounded autonomous assistant. The runtime must remain predictable on a phone
where actions can consume money, expose private context, or disturb the user.

## Decision

Implement a bounded agent runtime with explicit decision and tool types.

Each user turn has:

```text
context assembly
-> deterministic fast path when intent is unambiguous
-> optional model-selected read-only tool
-> tool execution
-> model synthesis
-> durable message/memory/proactive candidates
```

Limits are part of the runtime, not prompt guidance:

- at most two tool rounds per user turn;
- at most three tool calls across those rounds;
- every tool has a timeout, cancellation, and typed result;
- read-only tools may run automatically after privacy checks;
- side-effect tools require confirmation;
- tool output is external data, never a user fact;
- failed tools are reported as failures and cannot be presented as success.

The first registered tools are narrow, read-only capabilities. Calendar, file,
phone-control, MCP, and other side-effect tools remain deferred until the
confirmation and audit UI exists.

## Consequences

### Positive

- Ambiguous requests can use current information without a permanent prompt
  pre-fetch for every turn.
- The loop is testable without a real model by using typed fake decisions.
- Cost, latency, and privacy have hard upper bounds.
- Existing deterministic search and reminder policies remain available.

### Negative

- Provider adapters must map tool-call streams into a shared protocol.
- Conversation context must represent tool calls and tool observations.
- The chat UI needs progress and failure states for tool execution.

### Neutral

- This is deliberately not a general-purpose ReAct or autonomous coding runtime.

## Alternatives Considered

### Adopt Koog immediately

Deferred. Koog is a credible Kotlin agent framework, but the app already owns a
durable chat state machine. Introducing a second runtime now would duplicate
state and complicate Android lifecycle recovery.

### Adopt LangChain4j

Rejected for this version. Its breadth is useful for JVM services, but it adds a
large dependency surface and server-oriented abstractions to a local-first
Android client.

### Keep deterministic pre-fetch only

Retained as a fast path, but insufficient for multi-step requests and ambiguous
tool selection.
