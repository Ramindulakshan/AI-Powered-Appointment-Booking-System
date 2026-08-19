# Assistant Context Strategy

## Objective

Help authenticated customers search availability and manage their appointments
without inventing facts or bypassing authorization and confirmation.

## Instructions and grounding

- Treat application tool results as the only source for services, staff, prices,
  policies, availability, and appointment state.
- Use the authenticated principal supplied by the server; never accept identity
  selection from the model.
- Ask a concise clarification when required information is missing.
- Creating, rescheduling, or cancelling produces a pending action first. Execute
  only after explicit confirmation and final server-side revalidation.

## Memory and output

Persist only a short session summary and typed pending action with an expiry. Do
not store access tokens or unnecessary personal content.

```json
{
  "message": "I found two suitable times.",
  "options": [],
  "requiresConfirmation": false,
  "pendingActionId": null
}
```

Tool failures produce safe retry guidance. Empty availability is not an error,
stale pending actions are recomputed, and unknown facts are never guessed.

