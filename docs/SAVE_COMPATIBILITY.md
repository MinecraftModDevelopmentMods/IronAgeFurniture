# Save compatibility

Minecraft 1.10.2 saves registry names, numeric block mappings, metadata and tile
NBT. A change to Java inheritance or package structure should not change those
identities. Keep a backup before updating a world or changing its mod set, and
use a copy when checking a conversion.

## Adding furniture to a pack with limited block IDs

The storage switches apply when Forge registers blocks at startup. Leave
`INTEGRATION_BIOMESOPLENTY` and `INTEGRATION_NATURA` enabled for any woods
you already use. Set the corresponding `STORAGE_BIOMESOPLENTY` or
`STORAGE_NATURA` option before the first upgrade, then use the same settings
on 1.12.2. The switches also cover dining chairs, tables and shelves.
They leave the vanilla wood choices available for Crayfish conversions.

If a world already contains those new pieces, keep their settings on.
Disabling them won't move their contents or convert them to another wood.

## Existing Iron Age Furniture worlds

The published 0.4.0.110021 release at commit
`fce2de35f87d0ee74d653094ec61800ba247eb94` provides the compatibility reference
for the existing seating, beds and lighting. Its
[registry-name inventory](REGISTRY-IDS-0.4.0.110021.txt) lists 185 blocks and
97 items with the six vanilla woods. It is a reference for that furniture,
not the complete registry of the current build or of Skys Furniture Core.
Optional wood variants and the current furniture families are described by
`gradle/furniture-catalog.json` and checked against
`gradle/furniture-catalog.snapshot`.

The persistent mod/resource namespace remains `ironagefurniture`. In
particular, existing worlds retain these tile identities:

- `ironagefurniture:padded_bench_colour`
- `ironagefurniture:upholstery_colour`
- `ironagefurniture:shield_chair`
- `ironagefurniture:metal_variant`

The entity registrations remain `ironagefurniture:seat` with local ID 0,
`ironagefurniture:thrown_lava_lamp` with ID 1 and
`ironagefurniture:released_lava_lamp` with ID 2.

Older untagged upholstery defaults to red. Existing shield chairs without
explicit shield data contain a plain shield; an empty frame is marked
explicitly so placing it cannot create a free shield. Older sconces without
metal data resolve to iron. Shield items retain their damage, enchantments,
name and banner design when stored and retrieved.

Ordinary bed metadata keeps facing in bits 0–1 and part in bit 2; double beds
use bit 3 for the side. Canopy beds use the remaining part bits and their
existing hidden right-side block. Moving placement logic to Core does not add
new state bits or replace those block identities.

## Storage and displayed items

IAF tile subclasses retain the saved IDs for dining tables, cupboards, drawers,
benches, racks and barrels while inheriting their behaviour from Core. Do not
register the shared Core tile class under an IAF tile name; a content-specific
subclass preserves the association between that name and its definition.

Surface items keep their real stacks and saved facing. `SurfaceItems` and
`SurfaceAxis` remain readable, including migration from the older single
`DisplayedItem`. Embedded shelf and low-table tags are described in the
[surface guide](SURFACE_DISPLAYS.md#saved-display-data).

The glass-vase tile uses `ironagefurniture:ornament_glass_vase`; the older
`ironagefurniture:glass_vase` tile name remains a read alias. Placed plants use
`Plant`, and an item-form vase stores its plant under `VasePlant`. Dye metadata
continues to select the sixteen vase colors.

Barrels keep the `barrel_wood_ironage_*` and `side_barrel_wood_ironage_*` block
names and the `ironagefurniture:barrel_wood_ironage` tile name. Fluid data uses
`Tank` and `Sealed`, with a 16,000 mB capacity. Orientation crafting copies the
item's NBT. Dry-goods and optional batch-processing data are separate from the
fluid tank.

Storage inventory readers retain unresolved item NBT when an item cannot be loaded.
They can restore it when the item becomes available again. This preserves
saved data; it does not make an absent mod's items usable. Avoid discarding a
container or portable item that still holds unresolved contents.

## MrCrayfish's Furniture Mod

IAF recognises these blocks and items from CFM 4.1.2.

| Crayfish furniture | Iron Age Furniture equivalent |
| --- | --- |
| Wooden chair | Classic chair of the same wood |
| Bench | Oak bench without a back |
| Wooden cabinet | Full-depth cabinet of the same wood |
| Kitchen cabinet | Full-depth oak cabinet |
| Wall cabinet | Half-depth oak cabinet |
| Wooden bedside cabinet | Bedside cabinet of the same wood, with items in the upper drawer |
| Wooden dining table | Dining table of the same wood |
| Wooden coffee table | Low table of the same wood |
| Placed or packed crate | Dark oak shipping crate, preserving contents and seal |
| Candle | One lit floor candle per placed block, or one candle per item |

CFM crates have no front. From 0.5.2 onwards, the first normal right-click
on a side of a converted crate sets its front, even after a restart. Choose
the side facing the aisle. Sealed crates stay sealed until you open the latch.
Packed crates face you when placed.

Earlier conversions cannot be told apart from crates you placed yourself.
If you are retrying an upgrade, use the backup you took before conversion.

Where CFM offers wood variants, IAF matches oak, spruce, birch, jungle,
acacia and dark oak. CFM's `dark_oak` maps to IAF's `big_oak` suffix.
The bench, kitchen cabinet and wall cabinet have no wood variant in CFM,
so they use oak. The target furniture must be enabled and registered.

When CFM is absent, recovery of supported missing furniture runs automatically,
regardless of the force-conversion options. IAF retains the old numeric block
mappings so chunks that have not been opened can still migrate after a restart.
It recovers supported saved item stacks as well as placed furniture.

To convert while CFM remains installed, enable
`options.FORCE_CFM_FURNITURE_CONVERSION` in `config/ironagefurniture.cfg` before
loading the world. It defaults to false and converts supported furniture as
chunks load. The older `FORCE_CFM_CHAIR_CONVERSION` option remains available for
chair-only conversion.

Both methods keep cabinets in place with their doors or drawers facing
the original direction. Kitchen cabinets keep all 15 slots and wall cabinets
keep all nine, with the extra space empty. Bedside cabinets keep their
original nine slots in the upper drawer, leaving the lower drawer empty.

`CFM_CONVERSION_RECIPES` controls the optional wooden-chair conversion recipes
when CFM is installed. It does not disable missing-furniture recovery.
Check for other CFM furniture before removing the mod. Only the types
listed above have replacements.

## Earlier development saves with brewing content

The released 0.4.0.110021 furniture had no registered brewing fluids, foudres,
pot stills or drinkware. Saves made with earlier experimental IAF brewing code
are handled separately by Iron Age Brewing's migration support.

Brewing maps the old `ironagefurniture:drinkware`, `fluid_bottle`, and the six
vanilla-wood foudre/pot-still block families to `ironagebrewing` names. The
multipart upper blocks are included. Its tile registrations accept the older
IAF names and write new saves with the Brewing namespace.

Global fluid names and fluid-stack NBT remain unchanged. Brewing queues its
legacy fluid registration through IAF's `LegacyFluidRegistration` callback so
Forge 1.10 retains the existing default fluid identities. This callback adds
nothing when Brewing is absent.

Foudre state includes its label, ingredient inventory, brewing progress and
port configuration. Pot-still state includes its input/output tanks, fuel,
current batch and port configuration. These are Brewing's save contracts;
Furniture does not register duplicate brewing appliances or fluids.

Check experimental-save migrations with a matching mod set on a disposable
copy. In particular, Forge 1.10 cannot safely merge a registry snapshot that
already contains both old and replacement numeric identities by blindly
remapping them onto one block. Published furniture compatibility and recovery
of experimental brewing saves are separate cases.
