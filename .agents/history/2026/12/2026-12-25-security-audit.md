---
name: Security Audit
description: Fixes of a security audit of the chronicler, its prompt, the write tools and the central login.
tags:
  - agents/history
date: 2026-12-25
---

# Security Audit

- A name a player chose could make the chronicler award anybody. `ChronicleBatch` lets it award only accounts of the current batch, at most three times. `ChroniclePrompt` marks event text as data between `<<<` and `>>>`.
- Titles, contents and event details could carry colour codes. `Text` of `api` removes them.
- A batch that failed after the agent had saved a story was written again. It is not put back now, and `ChronicleBatch#end` stops an agent that still runs.
- An agent that never answered blocked the chronicler until a restart. `StoryAgent` gives up after 15 minutes.
- The four writing tools return true from `needsConfirmation`, so a person confirms each call. The instances of MCStory's own agent return false.
- MCLibs 0.7.0: `central_server.token` takes an issued key that signs each request, and the central address must use https.
- Checked: `./gradlew build` passes. No agent and no central server was run.
