# Hired Hands 0.7.1 to NeoForge 1.21.1 (IN PROGRESS, does not compile yet)
Original by OscarWays, MIT licence (see LICENSE). https://github.com/OscarRamirezdeArellano/hired-hands

Done: build config, version ranges, recipe format, removal of 26.x item definitions, a few class renames.

Round 2 done (untested): save data, item transfer, tooltips, registration, renderers, screen.
Round 3: fixed the compile errors from the first GitHub log. Long-distance pathing is no longer extended (setRequiredPathLength has no 1.21.1 equivalent).
Round 4: fixed the 11 errors from the next log.
Round 5: added modLoader and loaderVersion to neoforge.mods.toml (the JAR was rejected without them); client events now registered on the mod bus.
Round 6 (untested): TaCZ guns (optional, loose ammo in the backpack), Knights & Heraldry swords and axes count as weapons.
Still to port (next compiler errors will locate these):
- Item and block registration, tooltips, spawn egg
- Other renamed or changed Minecraft methods

Check after it compiles: item models, spawn egg, loot tables, tags.
