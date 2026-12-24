---
name: release-a-version
description: Cut a mcstory release through a release/{version} branch, the project-version bump and a changelog under wiki/logs.
metadata:
  tags: agents/skill area/release
  related: "release-workflows build-and-test repository-map"
  updated: "2026-12-24"
---

# Release a Version

Publish a new `MCStory` version by merging a `release/{version}` pull request into `master`.

## When to Use

- A set of merged changes is ready to ship as a new SemVer version.

## Prerequisites

- The owner approved the new version. `project-version` in `gradle.properties` is still the previous one.
- No tag `v{version}` exists yet. The shared Publish workflow stops when it does.

## Steps

1. Branch from `master` as `release/{version}`, using the new `{Major}.{Minor}.{Patch}`.
2. Set `project-version={version}` in `gradle.properties`.
3. Add `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md`, following the layout of the existing logs such as `wiki/logs/0/7/0/CHANGELOG.md`. The Release workflow uses it as the release notes.
4. Run `./gradlew build` with `GITHUB_ACTOR` and `GITHUB_TOKEN` set.
5. Open a pull request into `master` and merge it. Publish then publishes the libraries and tags `v{version}`, and Release attaches the jar. Both call the shared `MCEngine/actions` workflows. An ordinary merge into `master` publishes nothing.

## Verification

- Tag `v{version}` exists and the GitHub release carries `MCStory-{version}.jar`.

## Troubleshooting

> [!failure] Publish did not tag
> The head branch name must start with `release/` and `{version}` must equal `project-version`. Retry with the `workflow_dispatch` trigger of Publish.

## Related

- [[release-workflows|Release Workflows]]
- [Build and Test mcstory](../build-and-test/SKILL.md)
