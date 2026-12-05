---
name: Build and Test mcstory
description: Build every module, run the tests, and produce the universal MCStory jar with the Gradle wrapper.
tags:
  - agents/skill
  - area/gradle
related:
  - "[[repository-map]]"
  - "[[release-workflows]]"
updated: 2026-12-05
---

# Build and Test mcstory

Compile all modules, run the tests in `common`, `tools` and `bukkit`, and produce `MCStory-{version}.jar`.

## When to Use

- After any change to code, resources or Gradle files.

## Prerequisites

- The `GITHUB_ACTOR` and `GITHUB_TOKEN` environment variables, so `settings.gradle` can resolve the `io.github.mcengine.build-logic` convention plugin from GitHub Packages.
- The optional `ENGINE_PLUGIN_JAR_PATH` environment variable, to also copy the jar to a server folder.

## Steps

1. Build everything and run the tests. The build finishes with `exportJar`.
   ```bash
   ./gradlew build
   ```
2. Build the universal jar on its own, when needed.
   ```bash
   ./gradlew :platforms:engine:shadowJar
   ```
3. Copy the jar to the root `build/` directory, and to `ENGINE_PLUGIN_JAR_PATH` when set.
   ```bash
   ./gradlew :platforms:engine:exportJar
   ```

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`.
- The jar is named `MCStory-{version}.jar`, where `{version}` is `project-version` in `gradle.properties`.

## Related

- [[repository-map|Repository Map]]
- [[release-workflows|Release Workflows]]
