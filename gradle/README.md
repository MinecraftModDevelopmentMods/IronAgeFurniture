# Build logic

`build.gradle` contains the Forge 1.10 setup: dependencies, Java 8 compilation,
development runs, processed resources and ordinary jars. The longer tasks live
in small, applied scripts so their purpose is easier to find. These scripts are
part of this repository; they are not separate Gradle plugins.

| Script | Purpose |
| --- | --- |
| `furniture-catalog.gradle` | Verify the generated furniture catalogue; regenerate it after intentional catalogue changes. |
| `wood-furniture-assets.gradle` | Generate and verify wooden furniture models from the chair wood catalog. |
| `verification/legacy-fixtures.gradle` | Rebuild and compare the checked-in old-world migration fixtures. |
| `verification/optional-integrations.gradle` | Inspect pinned optional-mod jars and run the opt-in packaged-server probe. |
| `verification/project-audits.gradle` | Check source resources, metadata, namespace, workflows and repository hygiene. |
| `release/artifacts.gradle` | Audit the three release jars, checksums and prepared bundle. |
| `release/publishing.gradle` | Set Maven publication details and require explicit remote credentials. |
| `ide/eclipse.gradle` | Prepare Buildship and keep normal Eclipse launches free of test/probe output. |
| `ide/phase5.gradle` | Build sibling addons, verify pinned mods and generate integration launches. |

The root build applies these scripts in dependency order and shares only the
few values they need. CI, Eclipse setup and the release workflow call the
existing task names directly, so renaming a task would also require updating
those callers.

For a routine local check, run `gradlew.bat clean check build javadoc
verifyReleaseArtifacts verifyReleaseChecksums`. Run `gradlew.bat prepareEclipse
verifyEclipseProductionClasspath` after changing the build or importing the
project into Eclipse. The optional-integration server probe is separate from
the routine build. It needs the pinned mod jars listed in
`verification/optional-integration-mods.json` and the official Forge installer
checked by `verifyOptionalIntegrationForgeInstaller`.

## Eclipse integration profiles

From the active IAF checkout, run `gradlew.bat preparePhase5Eclipse` with
Java 17 for Gradle and a Java 8 toolchain for the game. Eclipse must have a
JavaSE-1.8 runtime configured. Refresh the project and choose a
`Phase5-<profile>-client` or `Phase5-<profile>-server` Java launch. Run the
task again after editing any of the three mods: the launches use the rebuilt
development JARs so classes and processed resources always match.
Every profile loads [Skys Furniture Core](../docs/FURNITURE_CORE.md) from
the sibling checkout or the configured artifact source.

| Profile | Additional mods |
| --- | --- |
| `furniture-only` | None |
| `furniture-brewing` | Iron Age Brewing |
| `furniture-harvestcraft` | HarvestCraft and the HarvestCraft addon |
| `furniture-brewing-harvestcraft` | Brewing, HarvestCraft and its addon, basePower, baseSteam, Base Metals and OreSpawn. JEI on the client. |
| `brewing-immersive-engineering` | Brewing, HarvestCraft and its addon, Immersive Engineering 0.10-61. JEI on the client. |
| `brewing-enderio` | Brewing, HarvestCraft and its addon, Ender IO 3.1.194 and EnderCore 0.4.1.67-beta. JEI on the client. |
| `brewing-mekanism` | Brewing, HarvestCraft and its addon, Mekanism 9.2.4.103 and MCMultiPart 1.4.0. JEI on the client. |
| `brewing-thermal-dynamics` | Brewing, HarvestCraft and its addon, Thermal Dynamics 2.0.11.19, Thermal Foundation 2.1.5.12, CoFH Core 4.1.12.17 and CodeChicken Lib 2.5.9.320. JEI on the client. |
| `brewing-extra-utilities-2` | Brewing, HarvestCraft and its addon, Extra Utilities 2 1.9.9. JEI on the client. |
| `brewing-xnet` | Brewing, HarvestCraft and its addon, XNet 1.5.0, McJtyLib 2.5.3, CompatLayer 0.3.1 and RFTools 7.16. JEI on the client. |
| `brewing-translocators` | Brewing, HarvestCraft and its addon, Translocators 2.1.4.55, CodeChicken Core 2.4.1.102 and CodeChicken Lib 2.5.9.320. JEI on the client. |
| `brewing-actually-additions` | Brewing, HarvestCraft and its addon, Actually Additions 1.10.2-r105. JEI on the client. |
| `brewing-refined-storage` | Brewing, HarvestCraft and its addon, Refined Storage 1.2.5 and MCMultiPart 1.4.0. JEI on the client. |
| `brewing-pressure-pipes` | Brewing, HarvestCraft and its addon, Pressure Pipes 1.3.1.27 and BdLib 1.12.5.1. JEI on the client. |
| `brewing-crafttweaker` | Brewing, HarvestCraft and its addon, CraftTweaker 3.0.26. JEI on the client. |
| `furniture-modern-metals` | Modern Metals 2.5.2.110021, Base Metals 2.6.0.110021 and OreSpawn 4.1.6.110021 |
| `furniture-base-gems` | Base Gems 2.5.0.110021, Base Metals 2.6.0.110021 and OreSpawn 4.1.6.110021 |
| `furniture-base-minerals` | Base Minerals 2.5.1.110021, Base Metals 2.6.0.110021 and OreSpawn 4.1.6.110021 |
| `full-modern-advantage` | Brewing, HarvestCraft and its addon, basePower, baseSteam, baseElectric, Base Metals and OreSpawn. JEI on the client. |
| `brewing-modern-advantage` | Brewing, basePower, baseSteam, baseElectric, Base Metals and OreSpawn, without HarvestCraft. JEI on the client. |
| `brewing-legacy-advantage` | Brewing, original Power Advantage, Steam Advantage, Electric Advantage, Base Metals and OreSpawn |
| `optional-woods` | Biomes O' Plenty, Natura, Mantle, Forestry and Immersive Engineering |

Default sibling projects are `../../IAB110/IronAgeBrewing` and
`../../IAFPHC110/IronAgeFurniture-PamsHarvestCraft-Addon`. Override them with
`-Pphase5BrewingDir=...` and `-Pphase5HarvestCraftAddonDir=...` as needed.
Ordinary `prepareEclipse` and Buildship sync still work with IAF alone.

The `optional-woods` client uses an 8 GB heap because baking all of the
enabled furniture models exceeds 4 GB. The Immersive Engineering, Ender IO,
Mekanism, Thermal Dynamics, Extra Utilities 2, XNet, Translocators,
Actually Additions, Refined Storage, Pressure Pipes and CraftTweaker brewing clients use 4 GB.
Other clients and all servers use 2 GB.
These limits are recorded in the fixture manifest and regenerated
with the launches.

To try Ender IO, run `Phase5-brewing-enderio-client`. Connect the foudre's
outlet to the pot still's inlet with Ender Fluid Conduits. Set the foudre end
to **Extract** and **Always active** and the still end to **Insert**.
Choose **Flood** on the still, then **Drain** on the foudre. Choose **Lock**
on the foudre to stop extraction. An aged batch of mead lets you check the
drink's age as well as the volumes at both ends.

To try Mekanism, run `Phase5-brewing-mekanism-client`. Place an Electric Pump
directly above a water source and supply it with power. Connect its top to
the upper inlet on the back of the foudre with Mechanical Pipes. Leave the
pipes on **Normal** and choose **Flood** on the open foudre. For a transfer
to the still, connect the lower outlet to the still's upper inlet, choose
**Flood** on the still and then **Drain** on the foudre.

Let the pipes empty before switching between batches of the same drink.
Mekanism 9.2.4.103 combines them in the pipe and keeps the first batch's
age and distillation data. Use separate lines for different grades if
the destination might fill up or close its inlet.

For Thermal Dynamics, run `Phase5-brewing-thermal-dynamics-client`. Fill a
barrel with water and leave it open. Connect it to the upper rear inlet of
the foudre with Fluiducts. Fit a Servo to the duct where it touches the
barrel and set its redstone control to **Ignored**. Choose **Flood** on
the foudre.

For drinks, run a separate line of plain Fluiducts from the lower outlet
of the foudre to the upper inlet of the pot still. Choose **Flood** on
the still and **Drain** on the foudre. The foudre pushes liquid itself.
Locking it stops new transfers, but liquid already in the ducts can still
reach the still. Empty the still's input before changing grades of the
same drink. The still combines compatible inputs and keeps the first age.

For Extra Utilities 2, run `Phase5-brewing-extra-utilities-2-client`.
Place a **Transfer Node (Fluids)** against the foudre's lower rear outlet.
Fit a **Transfer Pipe** into the node itself, then extend the line to the
upper rear inlet of the still. Choose **Flood** on the still and **Drain**
on the foudre. Keep redstone power away from the node. **Lock** stops new
extraction. A node can still deliver fluid it has already collected.

To supply water, put a **Transfer Node (Fluids)** directly above one
corner of a 2×2 pool of water source blocks, facing down. You can place
the node on a temporary block, then replace that block with water. Give
the node **Upgrade Mining** and place a **Creative Mill** for Grid Power.
Fit the first pipe into the node and run the line to the foudre's upper
rear inlet. Set the foudre to **Flood**.

For XNet, run `Phase5-brewing-xnet-client`. Place a **Connector** on the
foudre's lower rear outlet and another on the still's upper rear inlet.
Join them with **Network Cable** of the same colour. Put a third connector
on the line and place a **Controller** against it. Place an RFTools
**Creative Powercell** against the controller and click **Out** in the
powercell screen.

Create a **Fluid** channel on the controller. Set the foudre connection
to **EXT** and the still connection to **INS**. Enable the channel.
Its column should show an orange **E** beside the foudre and a blue **I**
beside the still.
Select **Flood** on the still and **Drain** on the foudre. The controller
only extracts as much as the destination can accept.

For Translocators, run `Phase5-brewing-translocators-client`. Place the
foudre and pot still back to back with one block of air between them.
Build the still one block lower so its upper inlet faces the foudre's
lower outlet. Sneak-right-click each port with a **Liquid Translocator**.
Both plates fit in the gap.

With an empty hand, right-click the centre of the still's plate to recess
it. Leave the foudre's plate raised. Select **Flood** on the still and
**Drain** on the open foudre. For faster transfers, apply glowstone dust
to the raised plate. To fill a foudre with water, use an open water barrel
as the source and recess the plate on the foudre's upper inlet instead.

For Actually Additions, run `Phase5-brewing-actually-additions-client`.
Place a **Fluid Collector** with its intake facing a corner of a 2×2 pool
of water sources. Put a **Fluid Laser Relay** on its back and another on
the foudre's upper rear inlet. Sneak-right-click to place a relay without
opening the vessel. Use a **Laser Wrench** to right-click the first relay
and then the second. Leave both on **Both Directions** and select **Flood**
on the open foudre.

For drinks, link a separate pair of relays on the foudre's lower outlet and
the pot still's upper inlet. Choose **Flood** on the still and **Drain** on
the foudre. An ordinary barrel needs active extraction. Right-click its
source relay with a **Compass** twice from the default mode to select
**Only out of adjacent Blocks**. Click the receiving relay once with the
compass for **Only into adjacent Blocks**. Hold the wrench to check the modes.

For Refined Storage, run `Phase5-brewing-refined-storage-client`. Face
the backs of the foudre and still towards one another with three blocks
between them. Put the still one block lower so the ports line up.

1. Attach an **Importer** to the foudre's lower outlet and an **Exporter**
   to the still's upper inlet. Sneak-right-click the ports to place them.
2. Put a **Creative Controller** between them and a **64k Fluid Storage
   Block** against the controller. For a longer run, connect them with **Cable**.
3. Switch **Type** from **Items** to **Fluids** on both devices. Leave the
   Importer filter empty. Set the Exporter filter with a bottle from the batch.
4. Choose **Flood** on the idle still, then **Drain** on the open foudre.
   Locking the source stops new imports. The Exporter can still deliver
   fluid already in the network.

For water, use a filled barrel as the source, put the Exporter on the
foudre's upper inlet and use a water bucket as the filter. Select **Flood**
on the foudre. The barrel needs no valve setting.

For Pressure Pipes, run `Phase5-brewing-pressure-pipes-client`.

* **Water.** Point a **High Pressure Pump** directly into the upper
  rear inlet of an open foudre. Place an **Infinite Water Source** against
  the intake of the pump, put a redstone block beside it and select **Flood**
  on the foudre. A pump also works for extracting fluid from a barrel.
* **Drinks.** Face the backs of a foudre and a pot still towards each
  other. Put the still one block lower and leave three blocks between the
  vessels. From the foudre's lower outlet, line up a **High Pressure Input**,
  a **High Pressure Pipe** and a **High Pressure Output** leading into the
  still's upper inlet. Point both connectors towards the still. Select
  **Flood** on the idle still, then **Drain** on the open foudre. The
  foudre pushes the drink into the line without a pump or redstone.

For CraftTweaker, run `Phase5-brewing-crafttweaker-client`. Put your
`.zs` files in `run-phase5/profiles/brewing-crafttweaker/client/scripts/`.
The dedicated server uses the corresponding `server/scripts/` folder.
Preparing Eclipse leaves your scripts alone.

The [sample script](verification/crafttweaker.zs) changes crafting,
brewing and distilling. The smoke runner installs it only in disposable
test directories. To try it in Eclipse, copy it into the client's scripts
folder and start a world. Check the foudre and still in JEI, then remove
the file and run `/mt reload` to restore the normal recipes. Use an idle
vessel when changing recipes during play.

After changing furniture family templates or wood catalog, run
`gradlew.bat updateWoodFurnitureAssets updateFurnitureCatalog` and
review the generated resource changes. Ordinary builds verify those files
without rewriting them.

[The fixture manifest](ide/phase5-fixtures.json) locks published file IDs and
checksums. The task fetches them through Curse Maven (JEI from BlameJared),
uses the existing optional integration hashes for the wood fixtures, and
remaps development copies. Launches that need extra access rules use isolated
Forge copies. Thermal Dynamics and Translocators launches supply the MCP
names needed by their startup plugins. In the development copy of CodeChicken
Lib, `PacketCustom` inherits `readVarInt` from Minecraft's packet buffer.
Keeping the original wrapper would make it call itself after remapping,
breaking the liquid animation. Remapping invalidates the CodeChicken JAR
signatures, so Renamer strips them from development copies. Eclipse may log
a fingerprint warning marked `FATAL` during startup. Loading continues.
The packaged tests use the signed originals.
Extra Utilities 2 supplies three methods under both their SRG and MCP names.
The development copy omits the redundant bridges so Forge's launch-time
remapping leaves one method per signature. The ordinary Forge
runtime, release artifacts and existing `run` directory are unchanged.
Each profile and side has its own `run-phase5/profiles` directory; preparation
refreshes its managed JARs and leaves its saves and config alone. Stop an
active game before refreshing, and accept the EULA in a new server profile
before launching it interactively.

For stock Forge tests, run `gradlew.bat stagePhase5PackagedServers` and
`installOptionalIntegrationServer` (which needs the verified installer).
Then run `gradle/verification/phase5-smoke.ps1 -Java8 <java.exe> -Mode
PackagedServer -ForgeServerTemplate <installed-server-directory>` in
PowerShell 7. The same script supports `-Mode Client` and `-Mode Server`
against the generated development launches, with optional `-Profile`
selection. Smoke runs use fresh disposable directories. The client test
adds a probe to its temporary directory, waits for the main menu and asks
Minecraft to shut down. Any crash report or unclean exit fails the test.
The Eclipse launches themselves contain no probe. The packaged test
checks the exact mod set and probes full, partial and zero fluid acceptance
on each Advantage family, including matching changes in the two vessels.
The Immersive Engineering test connects the vessels with Fluid Pipes in
both directions and checks drink tags, partial fills, extraction and locking.
It also checks that a directly attached Fluid Pump can extract plain wash
but cannot take a drink with age or distillation data.

The Ender IO test runs all three fluid conduit tiers. Basic conduits can
still contain liquid after the source empties, so allow the line to drain
before comparing volumes. The shared Ender line feeds water to a foudre
and aged rum to a barrel with only 75 mB of space. The test checks the
contents at both ends, including age and distillation count.

The Mekanism test checks all four Mechanical Pipe tiers, including Normal
and Pull connections. It pumps water into a foudre, sends rum and mead to
stills and checks that a blocked line finishes draining once the barrel
has room again.

The Thermal Dynamics test runs basic, Hardened, Signalum-Plated and
Super-Laminar Fluiducts. It checks Servo extraction from a barrel, drink
data in both directions, a closed inlet, a second age of mead waiting for
the line to clear and a barrel with only 75 mB of free space.

The Extra Utilities 2 test uses the original mod JAR on a packaged server.
It checks renewable water, aged mead, triple-distilled rum, and the volume
held inside the transfer node while the receiver is closed or full.

The XNet test powers three independent controllers with Creative Powercells.
It checks both connector types, a disabled face, a closed inlet and a
nearly full barrel. It compares drink age and distillation data as well as
the volume remaining at each end.

The Translocators test pairs Liquid Translocators across a single block.
It checks normal and glowstone transfer rates, a closed still, water from
a barrel, tagged drinks in both directions and a barrel with only 75 mB
of space remaining.

The Actually Additions test connects real Fluid Laser Relays with a Laser
Wrench. It counts water in both the collector and the foudre, checks tagged
drinks over multiple transfers, and uses active extraction between barrels
to verify that a nearly full destination accepts only the remaining space.

The Refined Storage test counts fluid in the network as well as both
vessels. It checks tagged drinks in both directions, a closed inlet,
partial water fills and rejected connections with the wrong device,
direction or mode.

The Pressure Pipes test checks the closed inlet and the transfer of aged
mead, then sends triple-distilled rum back into a nearly full foudre.
It also tests powered and unpowered pumps with an infinite water source
and a pair of barrels.

The baseSteam and Steam Advantage profiles run a steam pump beside a
single water source. With the foudre inlet locked, the pump must hold
the entire bucket. Opening the inlet must deliver exactly that bucket
through the connected pipes.
