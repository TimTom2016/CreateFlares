<p align="center"><img src="src/main/resources/create_flares.png" width="160" alt="Create: Flares"></p>

<h1 align="center">Create: Flares</h1>

<p align="center">
<img alt="Minecraft 1.21.1" src="https://img.shields.io/badge/Minecraft-1.21.1-62b47a?style=flat">
<img alt="NeoForge" src="https://img.shields.io/badge/Loader-NeoForge-d7742f?style=flat">
<img alt="Create 6.0.10+" src="https://img.shields.io/badge/Create-6.0.10+-5297d1?style=flat">
</p>

Create addon that burns, boils and deletes stuff you have too much of.

## Features

- Flarestack
    - Burns fluids. Pump them in from below, they're gone.
- Flusher
    - Deletes items using lava. Takes them from the top or over the two low walls.
- Evaporator
    - Boils fluids until something is left over
    - Gets faster with heat from below, like a Blaze Burner.
- Gravity Well
    - Put in 10,000 buckets of water or lava, get infinite water or lava. Yes, ten thousand. There's a config
    - Can be moved with contraptions. If you break it, the fluid is gone.
- Redstone Valve
    - A fluid valve, but with redstone.
- Residue Tray
    - Collects the ash from burning items by the flusher. Just place it below and collect everything.
- Ash
    - Can be used with the evaporator to generate gunpowder and redstone.
- Soot Collector
    - Similar to Residue Tray but placed on top of Flarestacks to collect Soot.
- Soot
    - Can be used to get coal, ink sacs and black dye
- Mechanical Retriever
    - Sucks up items lying around and shoots them into a storage. Right-click the storage with it before placing it.
    - Has a filter, and can be set to only take items that are about to despawn.

## Requirements

- Minecraft 1.21.1
- NeoForge
- [Create](https://modrinth.com/mod/create) 6.0.10 or a later 6.0.x
- JEI, optional

## Modpacks

- Evaporator recipes are normal datapack recipes, type `create_flares:evaporation`
- Numbers like burn speed, tank size and Gravity Well size are in the server config
- Fluid tags:
    - `create_flares:gravity_well/allow` and `create_flares:gravity_well/deny`: what the Gravity Well takes. `fluidMode`
      in the config picks which one is used
    - `create_flares:not_burnable`: what the Flarestack refuses. Does nothing until you set `deniedFluids` to `TAG`

## License

MIT, except the ash and soot textures, see below.

## Credits

- The [Create](https://github.com/Creators-of-Create/Create) team, for the mod this one can't run without. They didn't
  make this addon, so don't bug them about it
- Ash and soot textures by [malcolmriley](https://github.com/malcolmriley), from
  [unused-textures](https://github.com/malcolmriley/unused-textures), licensed under
  [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).