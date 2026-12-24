# 001: Modular monolith with history kept from day one

**Context.** One developer, one database, and calculations that must be explainable later.

**Decision.**
- One Spring Boot application, split into packages by domain (`portfolio`, `eligibility`, `margin`, ...).
- Valuations are appended with a timestamp, and haircuts belong to a numbered schedule. Neither is overwritten.
- Flyway owns the schema. Hibernate only validates it.

**Consequences.** A past result can be recalculated from the same inputs. Queries must choose a point in time explicitly, which makes them slightly longer.
