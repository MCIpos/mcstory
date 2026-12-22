---
name: 0001 Adopt the MCEngine Convention Plugin
description: The root build applies the shared io.github.mcengine.build-logic Gradle plugin instead of copying build logic.
tags:
  - agents/decision
date: 2026-11-08
status: accepted
related:
  - "[[repository-map]]"
---

# 0001 Adopt the MCEngine Convention Plugin

## Context

The root `build.gradle` copied build logic that other plugin repositories also carried.

## Decision

Apply `io.github.mcengine.build-logic` in the root `build.gradle`, which adds `tools` to `publishedModules`. Released as 0.2.2.

## Consequences

- The build adopts new conventions by raising the plugin version. Since 0.3.0 the plugin comes from the Gradle Plugin Portal and also supplies the module dependencies, JUnit, the POMs and the shaded jar: [[2026-12-22-optimize-plugin]].

## Evidence

- [[2026-11-08-gradle-plugin-adoption]]
- [[repository-map]]
