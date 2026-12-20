# Upgrading to Forge 26.4 Phase 4

Keep the original world and its mod installation. Test the upgrade on a copy, and never reopen a world saved by 26.4 in an older Minecraft version.

Version `0.4.0.2604001` carries the Phase 4 furniture and lighting from Forge 26.3 to 26.4. Use Forge jars throughout the installation; a matching Minecraft version does not make a NeoForge dependency usable on Forge.

## Furniture and stored items

The upgrade bridge handles supported placed furniture, multiblock parts, upholstery, sconce metals and stored shields. It also visits player and Ender Chest storage, containers, nested inventories and dropped stacks before obsolete IDs and subtype data can be discarded.

Missing old colour information defaults to red; missing metal information defaults to iron. Known Base Metals materials retain their identity when the provider is absent. Furniture that has already been updated is left alone on later loads.

Sconce frame materials now have separate placed-block IDs. Existing frame item IDs and the original iron block IDs are retained. Legacy subtype numbers, `Metal` data and shared-block `metal` properties are converted while preserving the installed light, facing and water state.

## Candles

- Old floor candles become uncoloured vanilla candles, preserving their count and applicable lighting and water state.
- Old wall candles become iron candle sconces in place, preserving their facing. Migration deliberately supplies a frame.
- Old candle-sconce count variants become one to four stored vanilla candles, preserving their frame material and lighting.
- Mixed-colour sconces save the original candle stacks and their complete components.

The old IAF candle recipes and creative entries are hidden. Standalone candles use vanilla behaviour. A sconce holds up to four candles: insert with a candle in hand and remove newest-first with an empty hand. Breaking it or removing its support releases the frame and stored contents.

## Optional mods

For Biomes O' Plenty furniture, install the separate Forge 26.4 BOP add-on alongside the core, BOP, GlitchCore and TerraBlender. Use the Forge 26.4 files of every mod, even where an upstream version number still starts with 26.3.

This target does not provide old BYG or Immersive Engineering furniture. Keep the original installation for worlds containing unsupported furniture or other missing third-party content. The supported legacy CFM chair conversion is not a whole-modpack converter and does not add Refurbished Furniture support. Forced conversion while CFM is installed remains off by default.

## Upgrade scope

The upgrade bridge reads supported furniture identities before Minecraft updates their level data. It cannot replace missing terrain or other mods from an old installation. Use a complete copy of the world and check its furniture, inventories and containers before accepting the upgrade.

Always keep the backup and any existing migration sidecar until your own copied world passes the [manual checklist](../MANUAL_TESTING.md).
