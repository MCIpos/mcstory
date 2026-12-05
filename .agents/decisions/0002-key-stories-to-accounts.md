---
name: 0002 Key Stories and Achievements to Accounts
description: Every story and achievement belongs to an account_type and account_uuid pair instead of a player UUID.
tags:
  - agents/decision
date: 2026-11-08
status: accepted
related:
  - "[[account-keys]]"
---

# 0002 Key Stories and Achievements to Accounts

## Context

Stories and achievements may concern a player or other kinds of account, and plugins keyed the same way share data.

## Decision

Key every story and achievement by `account_type` plus `account_uuid`. A story with no account is about the server as a whole. A player resolves to `player` plus the player UUID, and MCIdentity is not read.

## Consequences

Storage names match the central server's. Released as 0.2.0, then 0.5.0 for profession wearing.

## Evidence

- [[2026-11-08-mcstory-accounts]]
- [[2026-11-14-profession-wearing]]
- [[account-keys]]
