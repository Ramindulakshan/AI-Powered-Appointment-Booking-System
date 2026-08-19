# Claude Project Guidance

@AGENTS.md

`AGENTS.md` is the authoritative project instruction file. Read and follow it
before planning, editing, reviewing, or running commands.

Claude-specific expectations:

- Read the relevant files and repository state before proposing changes.
- Keep implementation plans and changes scoped to the current user request.
- Use the architecture, API, AI-context, design-system, and testing documents under
  `docs/` once they exist.
- Do not introduce Docker; this project intentionally uses local tooling.
- Do not duplicate or silently override rules from `AGENTS.md` in this file.
- When using sub-agents, give each one non-overlapping ownership and retain final
  integration and verification responsibility in the primary session.
