# Immortality Loop — Build Guide

## Purpose

A Fabric client experiment for Minecraft Java 26.3. Press **K** to toggle a loop that writes the local player's `LivingEntity.damageCooldownTime` back to 20 on every client tick.

Minecraft's normal damage cooldown is 20 ticks. The first 10 ticks are the familiar 0.5-second damage-immunity window for most equal-or-weaker follow-up hits. Stronger damage can still apply the excess.

## Important multiplayer limitation

This project changes only the client-side player object. A remote server calculates player damage using its own server-side entity and timer. It does not receive this local field write, so this mod does **not** make a player immortal on a normal public anarchy server. The loop is useful for testing the timer locally, but it is not a server bypass or a confirmed exploit.

Actual server-side invulnerability requires a server plugin/mod or a specific flaw in that server's implementation. This project does not claim to provide either.

## Prerequisites

- Minecraft Java Edition **26.3**.
- Fabric Loader **0.20.1** or newer compatible with 26.3.
- Fabric API **0.167.0+26.3** or compatible.
- JDK **25** or newer.
- Gradle **9.9.3** for local builds.

## Build locally

1. Install JDK 25 and make sure `java -version` reports version 25 or newer.
2. Open this folder in a terminal.
3. Run `gradle clean build`.
4. The mod is created in `build/libs/immortality-loop-1.0.0.jar`.

## Build with GitHub Actions

The repository workflow `.github/workflows/immortality-loop.yml` builds this project with JDK 25 and publishes a prerelease asset when the `immortality-loop` branch is updated.

## Usage

1. Install Fabric Loader for Minecraft 26.3 and Fabric API.
2. Copy `immortality-loop-1.0.0.jar` into `.minecraft/mods`.
3. Start the Fabric 26.3 profile.
4. Press **K** to toggle the local cooldown refresh. Press **K** again to disable it.
5. The key can be rebound in Options → Controls → Key Binds → Immortality Loop.

## Offset disclaimer

The Mixin targets the named `LivingEntity.damageCooldownTime` field, not a hard-coded memory offset. This is version-specific and must be checked again after Minecraft updates.
