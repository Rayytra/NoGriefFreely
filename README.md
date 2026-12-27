# NoGriefFreely
### A way to stop griefing while still having freedom when you play
Limits what TNT, end crystals and respawn anchors can break, and stops withers from being summoned near builds. Creepers, fire and players breaking blocks aren't covered.

>Tested on Paper 26.3, should work on Purpur\
>**⚠️ Should work from versions 26.1.2 to 26.3, untested**\
>**⚠️ Currently incompatible with Spigot/Bukkit/Folia**\
>If using Velocity or BungeeCord, put it on your Paper servers, not the proxy

## Commands
Use `/nogrieffreely` or `/ngf`, needs `nogrieffreely.commands` permission
- `/<command> help` Displays all the commands
- `/<command> info` Displays the plugins version and info
- `/<command> reload` Reloads the plugin's config.yml

## Config
`enable-protections: true/false` Enables the plugin

Three explosion categories:
- `tnt-behaviour` applies to tnts and tnt minecarts
- `crystal-behaviour`
- `anchor-behaviour`
>each has these fields:
>- `enable-protection: true/false` Enables the protection for the explosive category, makes blocks not in `breakable-blocks` immune to the explosive category
>- `breakable-blocks: ` Lists blocks that are breakable by the explosive category

**`wither-behaviour`** category:\
Withers don't spawn near builds set by these settings,
- `enable-protection: true/false` Enables protection against withers
- `first-distance: 48` How many blocks to look in every direction
- `extra-distance: 16` How much further to look if the last check found something
- `max-checks: 3` How many times to look (48, then 64, then 80 blocks)
- `max-rating: 5` Blocks the wither if more than this many build blocks are found
- `build-blocks: ` List of blocks to count as an unnatural block or a 'build'

Block lists use names like `- STONE`:
- `"*_BED"` means everything ending in `_BED` (keep the quotes)
- Item frames, paintings, armor stands, minecarts and boats work too, like `- ITEM_FRAME`
- `[]` means an empty list

## ToDo
- [ ] Compatibility with Spigot, Bukkit, and Folia
- [ ] Backporting for versions before 26.1.2
- [ ] Add beds (maybe)
