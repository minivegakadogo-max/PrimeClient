# PrimeClient

A blue, sharply designed client-side Fabric client for Minecraft Java 26.3.

## Features

**Combat**
- KillAura - faces and hits the closest player inside range (adjustable range and CPS)
- Velocity - keeps only a percentage of the knockback you take

**Movement**
- Fly - creative-style flight with a speed dial
- Speed - boosts ground movement
- NoFall - cancels fall damage

**Player**
- AutoSprint - sprints while you hold forward
- Scaffold - auto-places a block under your feet

**Visual**
- XRay - only ores, chests, spawners, portals and obsidian render (mixin driven)
- Fullbright
- Zoom

**Misc**
- BaseFinder - scans the loaded chunks and prints the coordinates of every chest, barrel, shulker, furnace, hopper, dispenser and spawner it finds, plus a live list on the HUD

**HUD**
- Watermark, FPS, coordinates, ping, clock, array list

## Usage

Press **RightShift** in game to open the ClickGUI. Left click a row to toggle a module, right click a row to open its sliders, click a slider bar to change the value.

## Build

```bash
./gradlew build
```

The jar lands in `build/libs/`.

## Install

Drop the jar into `.minecraft/mods` together with Fabric Loader 0.20.1+ and Fabric API 0.167.0+26.3.
