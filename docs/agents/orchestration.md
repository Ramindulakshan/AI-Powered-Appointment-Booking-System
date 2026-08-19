# Agent Orchestration

Use Discuss → Plan → Execute → Verify → Ship. The primary agent owns the plan and
integration. Backend, admin, and Flutter agents may work in parallel only with
non-overlapping directories. Review agents normally stay read-only.

State persists through the plan, version-controlled documents, tests, and Git diff.
Each handoff records owned files, acceptance criteria, commands, failures, and
remaining risks. Recover from repository state rather than conversational memory.

