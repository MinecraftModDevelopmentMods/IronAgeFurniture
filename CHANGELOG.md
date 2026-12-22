# IronAgeFurniture 0.5.3.110021

If you're short of block IDs on 1.10.2, you can now keep your Biomes O' Plenty
and Natura chairs, benches and beds without adding all the new tables, dining
chairs and storage in those woods.

Both options are on by default. To leave out the new pieces, set
`STORAGE_BIOMESOPLENTY` or `STORAGE_NATURA` to `false` in `ironagefurniture.cfg`
before you first load the world with the new furniture.

# IronAgeFurniture 0.5.2.110021

Crates converted from MrCrayfish's Furniture Mod used to face south, which
could leave the latch against a wall or another crate. Right-click the side
you want to use as the front. The crate remembers your choice. If it's
sealed, you'll still need to undo the latch.

This applies to crates converted with this version. If you've already run
the conversion, start again from your backup to get the fix.

# IronAgeFurniture 0.5.1.110021

Crafting a dark oak Bench with any of the 16 carpet colours now gives you a
dark oak Padded Bench. Previously the frame changed to oak. Benches already
crafted or placed keep their existing wood and colour.

Install [Skys Furniture Core 0.1.0.110021](https://www.curseforge.com/minecraft/mc-mods/skysfurniturecore/files/10394577)
on both the client and the server.

**Using Iron Age Brewing?** If your Brewing build requires Iron Age Furniture
0.5.0.110021 exactly, keep that version installed until you have a compatible
Brewing build.

# IronAgeFurniture 0.5.0.110021

**New required dependency** — Install [Skys Furniture Core 0.1.0.110021](https://www.curseforge.com/minecraft/mc-mods/skysfurniturecore/files/10394577)
on both the client and the server before loading a world. Back up your world
before enabling automatic conversion of MrCrayfish's Furniture Mod blocks.

- Convert Crayfish benches, kitchen cabinets, wall cabinets and candles when
  the mod is removed or forced conversion is enabled. Cabinet items keep
  their original slots.
- Keep cabinet doors and bedside drawers facing the same way when converting
  wooden furniture from MrCrayfish's Furniture Mod.
- Craft two matching half-depth drawer units from one full-depth drawer unit,
  replacing the separate plank-and-stick recipe.
- Keep full-depth and half-depth drawer units horizontally separate when
  placed while sneaking, retaining that choice after save/reload and allowing
  vertical stacking.
- Keep dropped sconce frames from burning in a shattered lava lamp's fire.
  The lamp still shatters and starts fire; the metal frame remains recoverable.
- Allow sconces to be mined by hand at the normal harvestable-block speed,
  retaining their metal and contents. Pickaxes remain faster.
- Relight extinguished candles and torch sconces with a torch, another candle,
  flint and steel or redstone power. Check existing power when placing or
  extinguishing a light, retaining its facing, metal and candle/torch count.
- Make drawer-unit drawers visibly pull out, with matching collision bounds
  for full-depth and half-depth units.
- Place two glass vases together on a shelf, with separate flower insertion,
  removal and saved item data for each vase.
- Require Skys Furniture Core for shared seating, multipart beds, tables,
  cabinets, drawers, shelves, racks, portable storage, produce displays,
  vases, lighting and barrel behaviour. Existing furniture keeps its saved
  IDs, metadata and inventory data.
- Keep IAF's furniture definitions small: register its content and assets,
  supply style choices and legacy tile factories, and inherit common
  interactions, automation, screens and rendering from Core. Shield chairs
  and lava-lamp traps retain their IAF-specific behaviour.
- Register vanilla display providers once in Core and resolve invisible
  surface reservations per content namespace. Other furniture mods can use
  the same library without depending on IAF or replacing its reservations.
- Add-on mods can opt into sealed barrel recipes with fluid and solid
  ingredients and outputs. By default the barrel uses its compact fluid screen,
  and Iron Age Brewing only adds drink ageing to ordinary barrels.
- Add half-depth shelving units in all 65 supported woods. Mount them on
  a wall or centre them on the floor, then join matching units horizontally
  and vertically. Both shelf levels hold items using the shared surface renderer.
- Port the v1 dining chairs in all 65 supported woods. Sneak-right-click an
  empty chair facing a dining table to tuck it underneath or pull it out.
  Craft one with four matching wooden slabs and two sticks.
- Restore upright 3D surface bottles for vanilla potions, empty and
  experience bottles, and registered addon bottles. Reuse the rack's
  liquid/tint model with bounds fitted to each surface descriptor.
- Read bottle tank contents directly so saved partial bottles retain their
  visible fill level and fluid colour on surfaces and in racks.
- Craft three barrels from six matching wooden planks and one central
  iron ingot, replacing the iron-nugget recipe.
- Simplify cabinet crafting to one chest and one matching wooden plank;
  no iron is required.
- Remove overlapping rail/divider faces in joined wall-mounted and
  freestanding bottle racks, including vertically stacked arrangements.
- Restore visible flower stalks and leaves inside surface vases by drawing
  plants before the glass and restoring the original stalk lighting.
- Reduce and angle bottle-rack inventory models for a centred isometric view.
- Keep displayed vases targetable when side-hit coordinates are rounded in
  click packets, restoring plant interactions and empty-hand retrieval.

- Port half-depth cabinets, upright and side fluid barrels, and wall or
  freestanding nine-bottle racks across all 65 supported woods. Preserve
  donor save identities, exact inventories, fluids, seals and bottle data.
- Give cabinet frames proportional bark UVs, aligned along each rail and
  post, for all full/half cabinet models and their open/paired variants.
- Add ordinary-barrel fluid controls and a container-gated seal packet.
  Brewing retains ownership of foudres, distilling equipment, drinks and
  container conversions through an optional vessel-interaction hook.

- Complete the exposed underside rails on inside and outside shelf corners,
  including every built-in content variant and supported wood.
- Split the creative inventory into chairs, benches, beds, lighting,
  tables/shelves, storage and decorations.
- Port all sixteen glass vase colours, their matching stained-glass recipes
  and removable plants. Vases use the shared surface renderer and preserve
  plant data on furniture and across reloads; drops separate vase and plant.

- Port the connected low tables and corner-aware wall shelves, including
  their lamps, candles, flower pots, books and records. Use the shared
  surface renderer for loose foods and addon items, with targeting and
  mining at the actual surface height.
- Expand dining tables, low tables, shelves and cabinets to the same
  65 wood variants as chairs, with matching recipes, textures and locale
  entries. Add reproducible asset generation and an 8 GB optional-woods
  client profile for the complete model set.

- Sneak-place known vanilla foods on full-height vanilla surfaces with an
  empty offhand. Keep their exact item data and the supporting block intact;
  broader item displays remain on IAF furniture. Modpacks can disable new
  food placements with `VANILLA_FOOD_SURFACES`.

- Give vanilla foods 3D surface models, including scored bread loaves,
  apples, vegetables, fish, meats, desserts, and soups in wooden bowls.
  Food uses the place-setting API and keeps its exact item data.

- Add the oak dining table and oak cabinet. Tables connect to their
  neighbours, and cabinets can pair into 54-slot storage. Both tops display
  items, with specialised renderers available through the surface API.

- Relight candle sconces when they are extinguished by a bucket while already
  receiving redstone power. Preserve the candle count, metal and facing;
  dry candles stay lit when the signal stops.

- Make a wall-mounted lava lamp fall out when its sconce is mined without
  Silk Touch. It shatters on landing, lighting dry ground or cooling into an
  obsidian chunk in water. The empty frame keeps its metal; right-click removal
  and Silk Touch still return an intact lamp.

Add extension points for surface item placement, interactions, and
client-only rendering. The update feed continues to advertise published
`0.4.0.110021`.

- Return sconce holders and their contents when mined by hand or with a weak
  tool, including twin torches, candles and hidden lighting states. Keep the
  original metal, tool-dependent mining speed and lava-lamp Silk Touch rules.
- Make wingback and throne upgrades shapeless. Require a matching carpet for
  a throne, so upgrading a wingback does not silently change its colour.
- Build canopy beds from a wooden bed, matching plank and matching carpet.
  Keep the wooden bed's colour, including older metadata-only bed items.
- Align the iron-nugget recipe with other metals: three nuggets make four
  empty sconces. Keep the 32-sconce ingot fallback when nuggets are unavailable.

- Let wooden and canopy beds burn like chairs. Fire consuming any bed part
  removes the whole bed, without leaving stray parts or dropping an intact bed.
- Preserve the original metal when a floor or wall lava-lamp sconce is mined.
  Silk Touch returns the empty sconce and intact lamp; ordinary mining drops
  the empty sconce and shatters the lamp into fire. Creative mining produces
  neither items nor fire.

# IronAgeFurniture 0.4.0.110021

Phase 4 furniture and lighting update for Minecraft 1.10.2 and Forge
12.18.3.2511.

- Add colour-preserving multiblock wooden and canopy beds, wingback chairs,
  and thrones. Untagged old items and placed furniture retain red upholstery.
  Register the wingback and throne upgrade recipes explicitly for each
  available wood, and validate their crafting results for all carpet colours.
- Make shield chairs removable and reattachable while preserving the complete
  vanilla shield item, including damage, banner design, enchantments, and name.
  Existing untagged chairs still contain a plain shield.
- Add twin-torch sconces, standalone and sconce-mounted candles, optional
  Mineralogy rock-salt sconces, and gold/Base Metals sconce materials. Existing
  iron IDs and facing metadata remain stable; missing metal data means iron.
- Give a carried candle a small animated flame and occasional smoke. The effect
  is visual only and does not need OptiFine; OptiFine's Dynamic Lights can also
  illuminate the surroundings while the candle is held.
- Release wall-sconce lava lamps on a redstone signal when air lies below.
  Released lamps land intact in Creative, but shatter and ignite in other modes.
- Expand to 17 locale choices, preserving Phase 3 labels and using English
  fallback where the older 1.0 translations lack newer padded-bench names.
  Include the colour labels used by upholstered furniture item names in every
  locale so crafted variants do not display raw translation keys.
- Add six CFM wooden-chair conversion recipes, a default-off forced-conversion
  option, and missing block/item recovery even when CFM is absent. The latter
  retains old numeric chair IDs for unopened chunks across restarts without
  remapping them onto already-registered IAF IDs in Forge 1.10.
- Fix forced CFM conversion for chairs stored in chests and other block
  inventories, and include chairs inside carried containers when a player joins.
- Keep CFM, Mineralogy, and Base Metals optional at runtime.
- Show Base Metals sconce variants only when the installed Base Metals build
  supplies their block textures. Older 1.10 builds do not include Antimony,
  Bismuth, or Pewter, so those variants no longer appear untextured.
- Give metal sconces a sturdier mining hardness and make their blast resistance
  follow the metal. Fix mined and picked sconces reverting to iron rather than
  retaining the metal they were made from.
- Keep the chosen upholstery colour when either padded bench type is mined,
  including benches joined to differently coloured neighbours.
- Restore Cold-Iron and Star-Steel sconce recipes by using the nugget names
  registered by Base Metals.

# IronAgeFurniture 0.3.0.110021

Phase 3 lighting release for Minecraft 1.10.2 and Forge 12.18.3.2511.

## Player-visible changes

- Add the Phase 3 lighting set: empty, torch, unlit-torch, redstone-torch,
  glow, lava, and redstone lamps and sconces, obsidian chunks, and hidden
  redstone-light states.
- Restore throwable lava lamps. Thrown and falling lamps shatter with a glass
  sound, ignite dry landing positions, damage struck entities, and become an
  obsidian chunk on contact with water.
- Render thrown lava lamps with their translucent lava-lamp item model instead
  of the unbound grey projectile fallback.
- Let placed lava lamps melt ordinary ice directly beneath them. Other ice
  variants are intentionally unaffected.
- Correct falling-lamp handling, survival and Creative drops, and redstone
  transitions.
- Keep internal lamp and sconce state blocks out of the creative inventory;
  only the player-placeable base items have item forms.
- Give ordinary wooden furniture normal wood flammability.
- Add all sixteen carpet colours to padded benches and padded back benches
  without adding registry IDs. Existing benches remain red, every segment in
  a connected mixed-colour run retains its own upholstery, and colours survive
  placement, drops, pick block, shape changes, and reloads.
- Use the vanilla wool textures for padded upholstery, allowing compatible
  resource packs to change the fabric used by benches.
- Select padded bench inventory models from item metadata during model baking,
  so every coloured subtype renders with its matching upholstery in GUIs.
- Preserve upholstery choices on crafted, Creative, dropped, picked, and
  copied benches, including compatibility data for future Minecraft upgrades.
- Register Biomes O' Plenty, Natura, Forestry, and Immersive Engineering
  furniture and Java recipes only when the relevant optional mod is loaded.
  Minecraft 1.10.2 does not use recipe advancements.

## Compatibility and development

- Preserve all surviving `ironagefurniture` registry, resource,
  configuration, entity, NBT, and saved-world identities from Phase 2.
- Move the supported Java namespace to `zone.moddev.mc.ironagefurniture` and
  publish as `zone.moddev.mc:iron-age-furniture:0.3.0.110021`.
- Modernize the build to ForgeGradle 7.0.34 and Gradle 9.6.1, pin Java 17 for
  Gradle in CI, and use a Temurin Java 8 compiler while allowing Eclipse to run
  Buildship on newer JVMs and use newer Java 8 patches.
- Add a deterministic furniture catalog and optional-integration checks.
- Produce reproducible main, sources, and Javadoc jars with SHA-256 checksums.
- Provide reproducible Eclipse/Buildship project metadata for contributors.
