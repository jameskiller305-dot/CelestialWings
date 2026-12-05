# Celestial Wings (Paper 1.21.11)

A standalone plugin: a heavenly Elytra. Separate from the Celestial Kingdom plugin, no dependency on it.

## Build
Java 21 + Maven:

    mvn clean package

Drop `target/CelestialWings-1.0.0.jar` into `plugins/`.

## Use
    /celestialwings give [player]
    /celestialwings reload
Permission `celestialwings.admin` (op) for the command, `celestialwings.use` (everyone) for the ability.
Also craftable (see `config.yml`).

## Features
- **Heavenly Flight (passive):** glides like a normal Elytra, golden particle trail while flying.
- **Divine Boost (ability):** while gliding with the Wings equipped, right-click or press the swap-hands key (F).
  Launches you forward like a firework rocket, 8 second cooldown. Bright golden flash, golden wings appear behind
  you, burst of white and gold particles and a strong trail.
- Right-click is ignored while holding a firework rocket, so rockets still work normally.
- Right-clicking with a completely empty main hand and empty offhand is not sent to the server by Minecraft, so use the swap key in that case.
