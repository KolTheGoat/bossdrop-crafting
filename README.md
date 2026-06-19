# BossDrop Crafting

Paper plugin that adds rare boss materials and a craftable Boss Core for ModForge OP weapon progression.

## Features

- Boss material drops from major bosses:
  - Warden -> Sonic Relic
  - Wither -> Withered Core
  - Ender Dragon -> Dragon Heart
  - Elder Guardian -> Ancient Scale
- `/bossdrop list` shows material sources.
- `/bossdrop give` gives all boss materials to operators.
- `/bossdrop summon` summons a high-health test Warden boss.
- Adds a craftable `Boss Core` recipe from boss relic items.

## Build

```bash
gradle build
```

The plugin jar will be in `build/libs/`.

## Install

1. Build the jar.
2. Copy `BossDropCrafting-1.0.0.jar` into your Paper server's `plugins/` folder.
3. Restart the server.

## Notes

This repository turns the BossDrop Crafting listing from ModForge Market into real plugin source code.
