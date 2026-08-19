# ADR-002: No Docker

Status: accepted

Development and verification use locally installed Java 21, MongoDB, Node.js, and
FVM-managed Flutter. Testcontainers and container-specific scripts are prohibited.
Agent code execution relies on the Codex workspace sandbox, scoped file ownership,
non-secret test configuration, and review before acceptance.

