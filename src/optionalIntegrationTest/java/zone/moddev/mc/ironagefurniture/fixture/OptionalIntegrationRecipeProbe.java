package zone.moddev.mc.ironagefurniture.fixture;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import zone.moddev.mc.ironagefurniture.BlockObjectHolder;
import zone.moddev.mc.ironagefurniture.IronAgeFurnitureConfiguration;
import zone.moddev.mc.ironagefurniture.init.WoodVariantHelper;
import zone.moddev.mc.ironagefurniture.api.Items.ItemBlockMetalVariant;
import zone.moddev.mc.ironagefurniture.api.MetalVariantHelper;
import zone.moddev.mc.ironagefurniture.api.MetalVariantHelper.MetalVariant;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityMetalVariant;
import zone.moddev.mc.skysfurniturecore.api.surface.ShelfLayout;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceContentRegistry;
import zone.moddev.mc.skysfurniturecore.api.surface.VanillaSurfaceFoods;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColourHelper;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

/** Exact-loader probe for legacy Java-side optional registration and recipes. */
@Mod(modid = OptionalIntegrationRecipeProbe.MOD_ID,
		name = "Iron Age Furniture Optional Integration Probe",
		version = "1",
		acceptableRemoteVersions = "*",
		dependencies = "required-after:ironagefurniture@[0.5.3.110021]")
public final class OptionalIntegrationRecipeProbe {

	public static final String MOD_ID = "ironagefurnitureintegrationprobe";
	static final Item SHELF_LAYOUT_SAMPLE = new Item().setRegistryName(MOD_ID, "shelf_layout_sample");

	private static final Logger LOGGER = LogManager.getLogger();
	private static final List<String> PROFILES = Arrays.asList(
			"biomesoplenty", "natura", "forestry", "immersiveengineering");
	private static final Map<String, String> MOD_IDS = new LinkedHashMap<>();

	static {
		MOD_IDS.put("biomesoplenty", "BiomesOPlenty");
		MOD_IDS.put("natura", "natura");
		MOD_IDS.put("forestry", "forestry");
		MOD_IDS.put("immersiveengineering", "immersiveengineering");
	}

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		if (System.getProperty("iaf.probe.phase5Mods") != null || Boolean.getBoolean("iaf.probe.surfaceBoundsClient")
				|| Boolean.getBoolean("iaf.probe.phase5Reload")) {
			GameRegistry.register(SHELF_LAYOUT_SAMPLE);
			SurfaceContentRegistry.Descriptor fruit = VanillaSurfaceFoods.find(new ItemStack(Items.APPLE)).descriptor
				.withShelfLayout(ShelfLayout.PRODUCE_TRAY).withProduceTray();
			SurfaceContentRegistry.register(SHELF_LAYOUT_SAMPLE, stack -> fruit);

			if (event.getSide().isClient()) {
				ShelvingPantryClientExtension.register();
			}
		}
	}

	@Mod.EventHandler
	public void serverStarted(FMLServerStartedEvent event) {
		if (Boolean.getBoolean("iaf.probe.lampMiningClient")
				|| Boolean.getBoolean("iaf.probe.surfaceBoundsClient")) return;
		MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
		if (SeatingProbe.run(server)) return;
		if (SurfaceAttachmentProbe.run(server)) return;
		if (Boolean.getBoolean("iaf.probe.standardRelighting")) {
			UnlitRelightingProbe.start(server);
			return;
		}
		LightingDefinitionProbe.write();
		if (Boolean.getBoolean("iaf.probe.candleBehaviour")) CandleBehaviourProbe.verify(server);
		if (BlockGeometryProbe.run(server)) return;
		if (BedPersistenceProbe.run(server)) return;
		if (CfmWorldProbe.run(server)) return;
		if (System.getProperty("iaf.probe.phase5Mods") != null) {
			Phase5StackProbe.start(server);
			return;
		}
		if (Boolean.getBoolean("iaf.probe.sconceRedstone")) {
			CandleSconceRedstoneProbe.start(server);
			return;
		}
		if (Boolean.getBoolean("iaf.probe.wallLavaMiningOnly")) {
			try { WallLavaMiningProbe.verify(server); }
			finally { server.initiateShutdown(); }
			return;
		}
		if (LegacyReloadProbe.run(server)) return;
		WallLavaMiningProbe.verify(server);
		LampHarvestProbe.verify(server);
		CandleBehaviourProbe.verify(server);
		SconceHarvestProbe.verify(server);
		BedFireProbe.verify(server);
		String requested = System.getProperty("iaf.probe.mods", "all");
		boolean absenceProbe = "absent".equals(requested);
		List<String> selected = absenceProbe ? new ArrayList<>()
				: "all".equals(requested) ? PROFILES : Arrays.asList(requested.split(",", -1));
		require(PROFILES.containsAll(selected),
				"Unknown optional-integration profile " + requested);

		Map<String, String> versions = verifyLoadedMods(selected);
		Map<String, Integer> blockCounts = verifyBlocks(selected);
		Map<String, Integer> recipeCounts = verifyRecipes(selected);
		int hiddenLightingBlocks = verifyHiddenLightingItems();
		if (Boolean.getBoolean("iaf.probe.metalSconce")) {
			verifyMetalSconce(server);
		}
		if (Boolean.getBoolean("iaf.probe.metalRecipes")) {
			verifyMetalRecipes();
		}
		if (Boolean.getBoolean("iaf.probe.upholstery")) {
			verifyPaddedBenchHarvest(server);
			verifyUpholsteredFurnitureHarvest(server);
		}
		if (Boolean.getBoolean("iaf.probe.sconceDrops")) {
			verifySconceDrops(server);
		}
		writeMarker(requested, versions, blockCounts, recipeCounts, hiddenLightingBlocks);
		LOGGER.info("IRON AGE FURNITURE OPTIONAL INTEGRATION PROBE PASSED: {} blocks, {} recipes",
				total(blockCounts), total(recipeCounts));
		server.initiateShutdown();
	}

	private static Map<String, String> verifyLoadedMods(List<String> selected) {
		Map<String, String> versions = new LinkedHashMap<>();
		Map<String, ModContainer> loaded = Loader.instance().getIndexedModList();
		for (String profile : PROFILES) {
			String modId = MOD_IDS.get(profile);
			ModContainer container = loaded.get(modId);
			if (selected.contains(profile)) {
				require(container != null, "Required integration mod is not loaded: " + modId);
				versions.put(profile, container.getVersion());
			} else {
				require(container == null, "Unselected integration mod is loaded: " + modId);
			}
		}
		return versions;
	}

	private static Map<String, Integer> verifyBlocks(List<String> selected) {
		Map<String, Integer> counts = new LinkedHashMap<>();
		List<String> missing = new ArrayList<>();
		List<String> unexpected = new ArrayList<>();
		for (ExpectedEntry expected : readExpectedEntries("expected-optional-blocks.txt")) {
			boolean present = Block.REGISTRY.containsKey(expected.id);
			if (selected.contains(expected.profile)) {
				increment(counts, expected.profile);
				if (!present) missing.add(expected.id.toString());
			} else if (present) {
				unexpected.add(expected.id.toString());
			}
		}
		require(missing.isEmpty(), "Optional furniture did not register: " + summarize(missing));
		require(unexpected.isEmpty(),
				"Optional furniture registered without its mod: " + summarize(unexpected));
		return counts;
	}

	private static Map<String, Integer> verifyRecipes(List<String> selected) {
		Set<ResourceLocation> outputs = new HashSet<>();
		for (IRecipe recipe : CraftingManager.getInstance().getRecipeList()) {
			ItemStack output = recipe.getRecipeOutput();
			if (output != null && output.getItem() != null
					&& output.getItem().getRegistryName() != null) {
				outputs.add(output.getItem().getRegistryName());
			}
		}
		Map<String, Integer> counts = new LinkedHashMap<>();
		List<String> missing = new ArrayList<>();
		List<String> unexpected = new ArrayList<>();
		if (Boolean.getBoolean("iaf.probe.storageWoods")) {
			verifyStorageWoods(outputs);
		}
		for (ExpectedEntry expected : readExpectedEntries("expected-optional-recipes.txt")) {
			boolean present = outputs.contains(expected.id);
			if (selected.contains(expected.profile)) {
				increment(counts, expected.profile);
				if (!present) missing.add(expected.id.toString());
			} else if (present) {
				unexpected.add(expected.id.toString());
			}
		}
		require(missing.isEmpty(), "Optional recipes did not register: " + summarize(missing));
		require(unexpected.isEmpty(),
				"Optional recipes registered without their mod: " + summarize(unexpected));
		return counts;
	}

	// Check the recipes as well as the blocks. A disabled wood must not craft a different finish.
	private static void verifyStorageWoods(Set<ResourceLocation> outputs) {
		List<String> families = Arrays.asList(
				"chair_wood_ironage_dining_", "table_dining_", "table_low_", "shelf_wall_",
				"cabinet_wood_ironage_", "half_cabinet_wood_ironage_", "bedside_cabinet_wood_ironage_",
				"drawer_unit_wood_ironage_", "half_drawer_unit_wood_ironage_", "storage_bench_wood_ironage_",
				"barrel_wood_ironage_", "side_barrel_wood_ironage_", "crate_wood_ironage_",
				"tool_rack_wood_ironage_", "bottle_rack_wood_ironage_", "shelving_unit_wood_ironage_");
		for (String wood : WoodVariantHelper.getEnabledWoodSuffixes()) {
			boolean enabled = (!wood.startsWith("biomesoplenty_") || IronAgeFurnitureConfiguration.STORAGE_BIOMESOPLENTY)
					&& (!wood.startsWith("natura_") || IronAgeFurnitureConfiguration.STORAGE_NATURA);
			for (String family : families) {
				ResourceLocation id = new ResourceLocation("ironagefurniture", family + wood);
				require(Block.REGISTRY.containsKey(id) == enabled, "Unexpected storage block registration for " + id);
				require(Item.REGISTRY.containsKey(id) == enabled, "Unexpected storage item registration for " + id);
				require(outputs.contains(id) == enabled, "Unexpected storage recipe for " + id);
			}
		}
	}

	private static int verifyHiddenLightingItems() {
		List<String> unexpectedItems = new ArrayList<>();
		List<String> missingBlocks = new ArrayList<>();
		List<String> expected = readResourceLines("expected-hidden-lighting-blocks.txt");
		for (String value : expected) {
			ResourceLocation id = new ResourceLocation(value);
			if (!Block.REGISTRY.containsKey(id)) missingBlocks.add(value);
			if (Item.REGISTRY.containsKey(id)) unexpectedItems.add(value);
		}
		require(missingBlocks.isEmpty(),
				"Hidden lighting state blocks did not register: " + summarize(missingBlocks));
		require(unexpectedItems.isEmpty(),
				"Hidden lighting state blocks registered ItemBlocks: " + summarize(unexpectedItems));
		return expected.size();
	}

	private static void verifyMetalSconce(MinecraftServer server) {
		require(MetalVariant.ADAMANTINE.isAvailable(),
				"Adamantine is unavailable in the installed Base Metals jar");
		WorldServer world = (WorldServer) server.getEntityWorld();
		BlockPos pos = world.getSpawnPoint().add(8, 48, 8);
		Block block = BlockObjectHolder.light_metal_ironage_sconce_floor_empty_iron;
		ItemBlock item = (ItemBlock) Item.getItemFromBlock(block);
		require(item instanceof ItemBlockMetalVariant, "Sconce item has no metal subtypes");
		FakePlayer player = FakePlayerFactory.getMinecraft(world);
		player.setHeldItem(EnumHand.MAIN_HAND,
				new ItemStack(net.minecraft.init.Items.IRON_PICKAXE));
		ItemStack sconce = new ItemStack(item, 1, MetalVariant.ADAMANTINE.getMeta());
		IBlockState placedState = block.getDefaultState();
		world.setBlockState(pos.down(), Blocks.STONE.getDefaultState(), 3);
		try {
			require(item.placeBlockAt(sconce, player, world, pos, EnumFacing.UP,
					0.5F, 0.5F, 0.5F, placedState), "Adamantine sconce placement failed");
			require(MetalVariantHelper.getMetal(world, pos) == MetalVariant.ADAMANTINE,
					"Placed Adamantine sconce lost its metal");
			TileEntity tile = world.getTileEntity(pos);
			require(tile instanceof TileEntityMetalVariant, "Placed sconce has no metal tile entity");
			require("adamantine".equals(tile.writeToNBT(new net.minecraft.nbt.NBTTagCompound())
					.getString("Metal")), "Placed sconce saved the wrong metal");
			float hardness = block.getBlockHardness(world.getBlockState(pos), world, pos);
			ItemStack picked = block.getItem(world, pos, world.getBlockState(pos));
			IBlockState state = world.getBlockState(pos);
			require(block.canHarvestBlock(world, pos, player),
					"Iron pickaxe cannot harvest the Adamantine sconce");
			float miningProgress = state.getPlayerRelativeBlockHardness(player, world, pos);
			require(block.removedByPlayer(state, world, pos, player, true),
					"Adamantine sconce could not be harvested");
			List<ItemStack> drops = block.getDrops(world, pos, state, 0);
			require(drops.size() == 1 && drops.get(0).getMetadata() == MetalVariant.ADAMANTINE.getMeta(),
					"Harvested Adamantine sconce dropped the wrong metal: " + drops);
			require(picked != null && picked.getMetadata() == MetalVariant.ADAMANTINE.getMeta(),
					"Pick-block lost the Adamantine metal");
			require(hardness >= 4.0F,
					"Adamantine sconce mines too quickly with an iron pickaxe: " + hardness);
			require(miningProgress > 0.0F && miningProgress <= 0.05F,
					"Iron pickaxe mines the Adamantine sconce in under one second: " + miningProgress);
			AxisAlignedBB dropArea = new AxisAlignedBB(pos).expand(1.0D, 1.0D, 1.0D);
			Set<Integer> existingItems = new HashSet<>();
			for (EntityItem entity : world.getEntitiesWithinAABB(EntityItem.class, dropArea)) {
				existingItems.add(entity.getEntityId());
			}
			block.harvestBlock(world, player, pos, state, tile,
					new ItemStack(net.minecraft.init.Items.IRON_PICKAXE));
			int actualDrops = 0;
			for (EntityItem entity : world.getEntitiesWithinAABB(EntityItem.class, dropArea)) {
				if (existingItems.contains(entity.getEntityId())) continue;
				ItemStack dropped = entity.getEntityItem();
				require(dropped.getItem() == item
						&& dropped.getMetadata() == MetalVariant.ADAMANTINE.getMeta(),
						"Harvest spawned a non-Adamantine sconce item: " + dropped);
				actualDrops++;
			}
			require(actualDrops == 1, "Harvest spawned " + actualDrops + " Adamantine sconces");
			LOGGER.info("Metal sconce probe passed: Adamantine hardness {}, iron-pick progress {} per tick",
					hardness, miningProgress);
		} finally {
			world.setBlockToAir(pos);
			world.setBlockToAir(pos.down());
		}
	}

	private static void verifySconceDrops(MinecraftServer server) {
		WorldServer world = (WorldServer) server.getEntityWorld();
		EntityPlayerMP player = FakePlayerFactory.getMinecraft(world);
		NetHandlerPlayServer previousConnection = player.connection;
		ItemStack previousTool = player.getHeldItemMainhand();
		GameType previousMode = player.interactionManager.getGameType();
		// Creative mining sends a block-update packet even for a server-only fake player.
		player.connection = new NetHandlerPlayServer(server,
				new NetworkManager(EnumPacketDirection.SERVERBOUND), player) {
			@Override
			public void sendPacket(Packet<?> packet) {
				// There is no client connection in this packaged-server probe.
			}
		};
		Block[] forms = {
				BlockObjectHolder.light_metal_ironage_sconce_floor_empty_iron,
				BlockObjectHolder.light_metal_ironage_sconce_wall_empty_iron,
				BlockObjectHolder.light_metal_ironage_sconce_floor_lava_iron,
				BlockObjectHolder.light_metal_ironage_sconce_wall_lava_iron
		};
		BlockPos origin = new BlockPos(128, 100, 128);
		int cases = 0;
		try {
			for (MetalVariant metal : MetalVariantHelper.getAvailableVariants()) {
				for (int form = 0; form < forms.length; ++form) {
					for (EnumFacing facing : EnumFacing.HORIZONTALS) {
						for (int mode = 0; mode < 3; ++mode) {
							boolean silkTouch = mode == 1;
							boolean creative = mode == 2;
							boolean lava = form >= 2;
							Block block = forms[form];
							BlockPos pos = origin.add((cases % 32) * 4, 0, (cases / 32) * 4);
							++cases;
							AxisAlignedBB dropArea = new AxisAlignedBB(pos).expand(1.0D, 1.0D, 1.0D);
							// A failed prior run can leave dropped items in this disposable test area.
							for (EntityItem previousDrop : world.getEntitiesWithinAABB(EntityItem.class, dropArea)) {
								previousDrop.setDead();
							}
							world.setBlockState(pos.down(), Blocks.STONE.getDefaultState(), 3);
							world.setBlockState(pos.offset(facing.getOpposite()), Blocks.STONE.getDefaultState(), 3);
							world.setBlockState(pos, block.getDefaultState()
									.withProperty(BlockHorizontal.FACING, facing), 3);
							MetalVariantHelper.setMetal(world, pos, metal);
							require(MetalVariantHelper.getMetal(world, pos) == metal,
									"Could not set sconce metal: " + metal);

							ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
							if (silkTouch) pickaxe.addEnchantment(Enchantments.SILK_TOUCH, 1);
							player.interactionManager.setGameType(creative ? GameType.CREATIVE : GameType.SURVIVAL);
							player.setHeldItem(EnumHand.MAIN_HAND, pickaxe);
							String context = block.getRegistryName() + " " + metal + " " + facing + " mode=" + mode;
							require(player.interactionManager.tryHarvestBlock(pos),
									"Could not mine sconce: " + context);

							int holders = 0;
							int lamps = 0;
							for (EntityItem entity : world.getEntitiesWithinAABB(EntityItem.class, dropArea)) {
								if (entity.isDead) continue;
								ItemStack drop = entity.getEntityItem();
								if (drop.getItem() == Item.getItemFromBlock(forms[0])) {
									require(drop.getMetadata() == metal.getMeta(),
											"Sconce drop lost its metal: " + context + " got=" + drop.getMetadata());
									holders += drop.stackSize;
								} else if (drop.getItem() == Item.getItemFromBlock(
										BlockObjectHolder.light_metal_ironage_block_floor_lava_clear)) {
									lamps += drop.stackSize;
								} else {
									throw new IllegalStateException("Unexpected sconce drop: " + context + " " + drop);
								}
								entity.setDead();
							}
							require(holders == (creative ? 0 : 1),
									"Incorrect empty-sconce drop count: " + context + " got=" + holders);
							require(lamps == (lava && silkTouch && !creative ? 1 : 0),
									"Incorrect intact-lamp drop count: " + context + " got=" + lamps);
							if (lava && !silkTouch && !creative) {
								// The wall vial now falls before shattering. This fixture's
								// floor is immediately underneath it, so settle it first.
								WallLavaMiningProbe.settleReleased(world, pos);
								require(world.getBlockState(pos).getBlock() == Blocks.FIRE,
										"Ordinary mining did not leave shattered-lamp fire: " + context);
							} else {
								require(world.isAirBlock(pos), "Mining left a block or fire behind: " + context);
							}
							world.setBlockToAir(pos);
						}
					}
				}
			}
		} finally {
			player.setHeldItem(EnumHand.MAIN_HAND, previousTool);
			player.interactionManager.setGameType(previousMode);
			player.connection = previousConnection;
		}
		LOGGER.info("IRON AGE FURNITURE SCONCE DROP PROBE PASSED: {} metals, 4 forms, 4 facings, "
				+ "ordinary/Silk Touch/Creative; {} mining cases", MetalVariantHelper.getAvailableVariants().size(), cases);
	}

	private static void verifyMetalRecipes() {
		Item sconce = Item.getItemFromBlock(
				BlockObjectHolder.light_metal_ironage_sconce_floor_empty_iron);
		int checked = 0;
		for (MetalVariant metal : MetalVariantHelper.getAvailableVariants()) {
			List<String> matchingTags = new ArrayList<>();
			if (metal != MetalVariant.GOLD && metal != MetalVariant.IRON) {
				for (String tag : OreDictionary.getOreNames()) {
					if (tag.equalsIgnoreCase("nugget" + metal.name().toLowerCase(Locale.ENGLISH))
							&& !OreDictionary.getOres(tag).isEmpty()) {
						matchingTags.add(tag);
					}
				}
				require(matchingTags.contains(metal.getNuggetOreName()),
						"No matching nugget tag for " + metal.name() + ": requested "
								+ metal.getNuggetOreName() + ", found " + matchingTags);
			}
			int recipes = 0;
			for (IRecipe recipe : CraftingManager.getInstance().getRecipeList()) {
				ItemStack output = recipe.getRecipeOutput();
				if (output != null && output.getItem() == sconce
						&& output.getMetadata() == metal.getMeta()) {
					int expectedCount = metal == MetalVariant.IRON
							&& OreDictionary.getOres("nuggetIron").isEmpty() ? 32 : 4;
					require(output.stackSize == expectedCount, "Wrong sconce yield for " + metal.name());
					recipes++;
				}
			}
			require(recipes == 1, "Expected one sconce recipe for " + metal.name()
					+ ", found " + recipes);
			checked++;
		}
		LOGGER.info("Metal sconce recipe probe passed: {} available metals each have one recipe", checked);
	}

	private static void verifyPaddedBenchHarvest(MinecraftServer server) {
		WorldServer world = (WorldServer) server.getEntityWorld();
		FakePlayer player = FakePlayerFactory.getMinecraft(world);
		player.setHeldItem(EnumHand.MAIN_HAND,
				new ItemStack(net.minecraft.init.Items.IRON_AXE));
		Block[] benches = {
				BlockObjectHolder.chair_wood_ironage_bench_padded_single_oak,
				BlockObjectHolder.chair_wood_ironage_bench_back_padded_single_oak
		};
		for (int index = 0; index < benches.length; index++) {
			Block block = benches[index];
			BlockPos pos = world.getSpawnPoint().add(16 + index * 4, 48, 8);
			for (PaddedBenchColour colour : PaddedBenchColour.values()) {
				IBlockState state = block.getDefaultState();
				try {
					world.setBlockState(pos, state, 3);
					PaddedBenchColourHelper.setColour(world, pos, colour);
					require(PaddedBenchColourHelper.getColour(world, pos) == colour,
							"Placed padded bench lost its upholstery: " + block.getRegistryName());
					TileEntity tile = world.getTileEntity(pos);
					require(block.removedByPlayer(state, world, pos, player, true),
							"Could not harvest padded bench: " + block.getRegistryName());
					List<ItemStack> drops = block.getDrops(world, pos, state, 0);
					require(drops.size() == 1
							&& PaddedBenchColourHelper.getColour(drops.get(0)) == colour,
							"Padded bench lost its colour after removal: " + block.getRegistryName()
									+ " / " + colour + " -> " + drops);
					AxisAlignedBB dropArea = new AxisAlignedBB(pos).expand(1.0D, 1.0D, 1.0D);
					Set<Integer> existingItems = new HashSet<>();
					for (EntityItem entity : world.getEntitiesWithinAABB(EntityItem.class, dropArea)) {
						existingItems.add(entity.getEntityId());
					}
					block.harvestBlock(world, player, pos, state, tile,
							new ItemStack(net.minecraft.init.Items.IRON_AXE));
					int actualDrops = 0;
					for (EntityItem entity : world.getEntitiesWithinAABB(EntityItem.class, dropArea)) {
						if (existingItems.contains(entity.getEntityId())) continue;
						ItemStack dropped = entity.getEntityItem();
						require(dropped.getItem() == Item.getItemFromBlock(block)
								&& dropped.getMetadata() == colour.getItemMetadata()
								&& dropped.hasTagCompound()
								&& colour.getSerializedName().equals(dropped.getTagCompound()
										.getString(PaddedBenchColourHelper.COLOUR_TAG))
								&& PaddedBenchColourHelper.getColour(dropped) == colour,
								"Padded bench spawned a drop with the wrong colour: " + dropped);
						actualDrops++;
					}
					require(actualDrops == 1, "Padded bench spawned " + actualDrops + " drops");
					require(world.isAirBlock(pos), "Harvested padded bench remained in the world");
				} finally {
					world.setBlockToAir(pos);
				}
			}
			LOGGER.info("Padded bench harvest preserved all 16 colours: {}",
					block.getRegistryName());
		}
	}

	private static void verifyUpholsteredFurnitureHarvest(MinecraftServer server) {
		WorldServer world = (WorldServer) server.getEntityWorld();
		FakePlayer player = FakePlayerFactory.getMinecraft(world);
		player.setHeldItem(EnumHand.MAIN_HAND,
				new ItemStack(net.minecraft.init.Items.IRON_AXE));
		String[] paths = {
				"bed_wood_foot_oak", "bed_wood_foot_left_oak",
				"bed_canopy_foot_lower_oak", "bed_canopy_foot_left_lower_oak",
				"chair_wood_ironage_wingback_oak", "chair_wood_ironage_throne_oak"
		};
		for (int index = 0; index < paths.length; index++) {
			Block block = Block.REGISTRY.getObject(new ResourceLocation("ironagefurniture", paths[index]));
			require(block != null && block != Blocks.AIR, "Missing upholstered furniture " + paths[index]);
			for (int part = 0; part < 2; part++) {
				BlockPos basePos = world.getSpawnPoint().add(64 + index * 8, 100, 8 + part * 8);
				ItemStack placedItem = UpholsteryColourHelper.createStack(block, 1,
						UpholsteryColour.PURPLE);
				try {
					world.setBlockState(basePos, block.getDefaultState(), 3);
					block.onBlockPlacedBy(world, basePos, world.getBlockState(basePos),
							player, placedItem);
					BlockPos harvestPos = part == 0 ? basePos
							: findUpholsteredPart(world, basePos, block);
					require(harvestPos != null, "No other part of " + paths[index] + " was placed");
					require(UpholsteryColourHelper.getColour(world, harvestPos)
							== UpholsteryColour.PURPLE,
							"Placed " + paths[index] + " part did not retain purple upholstery");
					IBlockState state = world.getBlockState(harvestPos);
					Block harvestedBlock = state.getBlock();
					TileEntity tile = world.getTileEntity(harvestPos);
					require(harvestedBlock.removedByPlayer(state, world, harvestPos, player, true),
							"Could not harvest " + paths[index] + " part " + part);
					List<ItemStack> drops = harvestedBlock.getDrops(world, harvestPos, state, 0);
					require(drops.size() == 1 && drops.get(0).getItem()
							== Item.getItemFromBlock(block)
							&& UpholsteryColourHelper.getColour(drops.get(0))
							== UpholsteryColour.PURPLE,
							"Upholstered furniture lost its colour after removal: "
									+ paths[index] + " part " + part + " -> " + drops);
					AxisAlignedBB dropArea = new AxisAlignedBB(harvestPos)
							.expand(2.0D, 2.0D, 2.0D);
					Set<Integer> existingItems = new HashSet<>();
					for (EntityItem entity : world.getEntitiesWithinAABB(EntityItem.class, dropArea)) {
						existingItems.add(entity.getEntityId());
					}
					harvestedBlock.harvestBlock(world, player, harvestPos, state, tile,
							new ItemStack(net.minecraft.init.Items.IRON_AXE));
					int actualDrops = 0;
					for (EntityItem entity : world.getEntitiesWithinAABB(EntityItem.class, dropArea)) {
						if (existingItems.contains(entity.getEntityId())) continue;
						ItemStack dropped = entity.getEntityItem();
						require(dropped.getItem() == Item.getItemFromBlock(block)
								&& dropped.hasTagCompound()
								&& UpholsteryColour.PURPLE.getSerializedName().equals(
										dropped.getTagCompound().getString(
												UpholsteryColourHelper.COLOUR_TAG))
								&& UpholsteryColourHelper.getColour(dropped)
								== UpholsteryColour.PURPLE,
								"Upholstered furniture spawned a drop with the wrong colour: "
										+ paths[index] + " -> " + dropped);
						actualDrops++;
					}
					require(actualDrops == 1,
							paths[index] + " spawned " + actualDrops + " drops");
					require(world.isAirBlock(harvestPos),
							"Harvested upholstered furniture remained in the world");
				} finally {
					for (int x = -2; x <= 2; x++) {
						for (int z = -2; z <= 2; z++) {
							for (int y = 0; y <= 2; y++) {
								BlockPos partPos = basePos.add(x, y, z);
								if (block.getClass().isInstance(world.getBlockState(partPos).getBlock())) {
									world.setBlockToAir(partPos);
								}
							}
						}
					}
				}
			}
			LOGGER.info("Upholstered furniture harvest preserved purple from base and another part: {}",
					paths[index]);
		}
	}

	private static BlockPos findUpholsteredPart(WorldServer world, BlockPos basePos, Block block) {
		for (int y = 0; y <= 2; y++) {
			for (int x = -2; x <= 2; x++) {
				for (int z = -2; z <= 2; z++) {
					BlockPos candidate = basePos.add(x, y, z);
					if (!candidate.equals(basePos) && block.getClass().isInstance(
							world.getBlockState(candidate).getBlock())) {
						return candidate;
					}
				}
			}
		}
		return null;
	}

	private static List<ExpectedEntry> readExpectedEntries(String resourceName) {
		List<String> lines = readResourceLines(resourceName);
		List<ExpectedEntry> result = new ArrayList<>();
		for (String line : lines) {
			String[] parts = line.split("=", 2);
			require(parts.length == 2, "Invalid probe entry: " + line);
			result.add(new ExpectedEntry(parts[0], new ResourceLocation(parts[1])));
		}
		return result;
	}

	private static List<String> readResourceLines(String resourceName) {
		InputStream stream = OptionalIntegrationRecipeProbe.class.getClassLoader()
				.getResourceAsStream(resourceName);
		require(stream != null, "Missing probe resource " + resourceName);
		List<String> result = new ArrayList<>();
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(stream, StandardCharsets.UTF_8))) {
			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				if (line.trim().isEmpty()) continue;
				result.add(line);
			}
		} catch (IOException exception) {
			throw new IllegalStateException("Could not read probe resource " + resourceName,
					exception);
		}
		return result;
	}

	private static void writeMarker(String profile, Map<String, String> versions,
			Map<String, Integer> blocks, Map<String, Integer> recipes,
			int hiddenLightingBlocks) {
		StringBuilder result = new StringBuilder()
				.append("status=PASS\n")
				.append("profile=").append(profile).append('\n')
				.append("optional_blocks_loaded=").append(total(blocks)).append('\n')
				.append("optional_recipe_outputs_loaded=").append(total(recipes)).append('\n')
				.append("hidden_lighting_blocks_without_items=")
				.append(hiddenLightingBlocks).append('\n');
		for (String name : PROFILES) {
			result.append("mod.").append(name).append('=')
					.append(valueOrEmpty(versions, name)).append('\n')
					.append("blocks.").append(name).append('=')
					.append(valueOrZero(blocks, name)).append('\n')
					.append("recipes.").append(name).append('=')
					.append(valueOrZero(recipes, name)).append('\n');
		}
		try {
			Files.write(Paths.get("optional-integration-pass.properties"),
					result.toString().getBytes(StandardCharsets.UTF_8));
		} catch (IOException exception) {
			throw new IllegalStateException("Could not write optional-integration marker",
					exception);
		}
	}

	private static void increment(Map<String, Integer> counts, String key) {
		counts.put(key, valueOrZero(counts, key) + 1);
	}

	private static int valueOrZero(Map<String, Integer> counts, String key) {
		Integer value = counts.get(key);
		return value == null ? 0 : value;
	}

	private static String valueOrEmpty(Map<String, String> values, String key) {
		String value = values.get(key);
		return value == null ? "" : value;
	}

	private static int total(Map<String, Integer> counts) {
		int result = 0;
		for (Integer value : counts.values()) result += value;
		return result;
	}

	private static String summarize(List<String> values) {
		int limit = Math.min(values.size(), 10);
		return values.subList(0, limit) + (values.size() > limit
				? " (and " + (values.size() - limit) + " more)" : "");
	}

	private static void require(boolean condition, String message) {
		if (!condition) throw new IllegalStateException(message);
	}

	private static final class ExpectedEntry {
		private final String profile;
		private final ResourceLocation id;

		private ExpectedEntry(String profile, ResourceLocation id) {
			this.profile = profile;
			this.id = id;
		}
	}
}
