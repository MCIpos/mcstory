# Changelog: 0.12.0

**Released:** 2026-12-25

Fixes from a security check of the plugin.

## Fixed

- A player name or item name with orders for the AI can no longer make it give achievements. The AI can award only players of the events it reads, at most three times for each group of events.
- A group of events that failed after something was saved is not written twice.
- An AI that never answers no longer stops the chronicle. MCStory waits 15 minutes at most.

## Changed

- An AI agent asks a person before it writes a story or gives an achievement. The own agent of MCStory does not ask.
- Colour codes are removed from events, stories and achievements.
- The central server must have an `https` address, unless it runs on the same machine. An issued key (`mcc_...`) signs each request and is never sent.

## Upgrading

Needs MCLibs 0.7.0 or newer. Update MCLibs first, then replace the jar and restart.
