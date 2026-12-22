---
name: 0005 Keep the Shared accounts Table Identical
description: The accounts table statement stays byte-identical to the copy in every plugin that shares it.
tags:
  - agents/decision
date: 2026-11-20
status: superseded
related:
  - "[[account-keys]]"
---

# 0005 Keep the Shared accounts Table Identical

## Context

MCMultiverse, MCRealm and other plugins keyed by `account_type` and `account_uuid` share one `accounts` table, created first by whichever loads first.

## Decision

Create `accounts` from `common/src/main/resources/schema/accounts/sqlite.sql`, register an account before writing a story or achievement, and reference it from `mcstory_stories` and `mcstory_achievements`. Every `plugin.yml` soft depends on MCMultiverse and MCRealm. Released as 0.6.0.

## Consequences

Superseded by [[0006-shared-code-from-mclibs]]: MCLibs ships the statement and checks it.

`SharedAccountsChecksumTest` pins the SHA-256 of the statement, so it must never be edited alone.

## Evidence

- [[2026-11-20-shared-accounts]]
- [[account-keys]]
