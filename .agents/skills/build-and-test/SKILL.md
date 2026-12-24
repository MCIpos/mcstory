---
name: build-and-test
description: Build every module, run the tests, and produce the universal MCStory jar with the Gradle wrapper.
metadata:
  tags: agents/skill area/gradle
  related: "repository-map release-workflows"
  updated: "2026-12-24"
---

# Build and Test mcstory

Compile all modules, run the tests in `common`, `tools` and `bukkit`, and produce `MCStory-{version}.jar`.

## When to Use

- After any change to code, resources or Gradle files.

## Prerequisites

- The `GITHUB_ACTOR` and `GITHUB_TOKEN` environment variables, so Gradle can resolve the MCLibs libraries from GitHub Packages.
- Network access. The `io.github.mcengine.build-logic` convention plugin comes from the Gradle Plugin Portal.

## Steps

1. Build everything and run the tests.
   ```bash
   ./gradlew build
   ```
2. Build the universal jar on its own, when needed.
   ```bash
   ./gradlew :platforms:engine:shadowJar
   ```

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`.
- The jar is in `platforms/engine/build/libs/`, named `MCStory-{version}.jar`, where `{version}` is `project-version` in `gradle.properties`.

## Related

- [[repository-map|Repository Map]]
- [[release-workflows|Release Workflows]]
