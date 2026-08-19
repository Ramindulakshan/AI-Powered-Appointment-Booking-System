# ADR-001: Modular Monolith

Status: accepted

Use one Spring Boot deployment with explicit domain modules. Distributed services
would add operational cost without improving this assignment. Module boundaries
and contracts preserve a future extraction path.

