[![Support me on Ko-fi](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/donate/kofi-singular-alt_vector.svg)](https://ko-fi.com/derexxd) 

> If this project helped you, please consider leaving some stars [on the Github](https://github.com/Derec-Mods)! 

Lightweight plugin that makes rotten flesh, fish, and any configured item compostable in vanilla composters, with full hopper automation for zombie spawner and mob farms.

Designed to be simple, server-friendly, and as vanilla as possible with zero NMS dependencies.

_This was created for use on my forever world, called "derex smp". Check it out in action, server ip: `mc.longhorns.dev`_

## Features
- Configurable `items` list in `config.yml` with custom compost chances (`0.0` to `1.0`), preconfigured with `ROTTEN_FLESH` and all raw fish (`COD`, `SALMON`, `TROPICAL_FISH`, `PUFFERFISH`)
- Player right-click composting with vanilla composter particles, fill/success/ready sounds, layer 0 100% guarantee, and no item consumption in Creative mode
- Automated hopper-to-composter feeding for auto bone meal farms, with vanilla bottom-hopper bone meal output and comparator updates
- Lightweight event-driven hopper tracking (no chunk scanning, cancels task when idle, skips unloaded chunks and redstone-locked hoppers) that respects `spigot.yml` `ticks-per.hopper-transfer`
- Compatible with claim/protection plugins (`ignoreCancelled`) and multi-version Paper/Purpur servers (1.16.5–26.x+)

## Join our dev discord!  
![Discord](https://i.imgur.com/u3V5mdF.png)
[https://discord.gg/HM5XEe6pW6](https://discord.gg/HM5XEe6pW6)

## ❤️ Credits:

Developed by DerexXD

This was created for use on my forever world, called "derex smp", and now I am sharing it with the world. The server is named after the COVID-era derex smp [sic], a Minecraft survival multiplayer server that ran from summer 2020 to early 2022, filled with lore, drama, and memories.

License: MIT
