---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the repository.
tags:
  - agents/state
updated: 2026-12-22
---

# Known Issues

## Only SQLite and central storage ^storage-backends

- **Where:** `common/`
- **Symptom:** No MySQL, PostgreSQL or MongoDB backend exists. Stories live in SQLite or on the central server.
- **Workaround:** Use `central` for a shared archive.
- **Evidence:** [[2026-11-08-mcstory-bootstrap]]

## No tests in api and the engine module ^limited-test-coverage

- **Where:** `api/`, `platforms/engine/`
- **Symptom:** Only `common`, `tools` and `bukkit` have test source sets.
- **Workaround:** See [Build and Test mcstory](../skills/build-and-test/SKILL.md).
- **Evidence:** `api/` and `platforms/engine/` have no `src/test` directory.
