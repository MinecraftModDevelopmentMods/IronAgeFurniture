package zone.moddev.mc.ironagefurniture.fixture;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import zone.moddev.mc.ironagefurniture.api.MetalVariantHelper;
import zone.moddev.mc.ironagefurniture.api.MetalVariantHelper.MetalVariant;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Exercises real registered lights, both hands and game modes, then waits for normal redstone ticks. */
public final class UnlitRelightingProbe {

	private final MinecraftServer server;
	private final WorldServer world;
	private final EntityPlayerMP player;
	private final List<Fixture> fixtures = new ArrayList<>();
	private int ticks;
	private int ignitionCases;

	private UnlitRelightingProbe(MinecraftServer server) {
		this.server = server;
		this.world = server.worldServerForDimension(0);
		this.player = FakePlayerFactory.getMinecraft(this.world);

		for (boolean wall : new boolean[] {false, true}) {
			for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
				this.add("candle_" + (wall ? "wall" : "floor"), facing, null);

				for (MetalVariant metal : MetalVariantHelper.getAvailableVariants()) {
					String prefix = "sconce_" + (wall ? "wall" : "floor");
					this.add(prefix + "_torch_iron", facing, metal);
					this.add(prefix + "_torch_iron_twin", facing, metal);

					for (String suffix : new String[] {"", "_two", "_three", "_four"}) {
						this.add(prefix + "_candle_iron" + suffix, facing, metal);
					}
				}
			}
		}

		this.verifyHeldIgnition();

		for (Fixture fixture : this.fixtures) {
			this.power(fixture, false);
			this.place(fixture, false);
			require(fixture.unlit.tickRate(this.world) == 2, "Unexpected ignition delay", fixture);
			this.power(fixture, true);
		}
	}

	public static void start(MinecraftServer server) {
		try {
			FMLCommonHandler.instance().bus().register(new UnlitRelightingProbe(server));
		} catch (RuntimeException failure) {
			server.initiateShutdown();
			throw failure;
		}
	}

	private void add(String name, EnumFacing facing, MetalVariant metal) {
		int index = this.fixtures.size();
		BlockPos pos = new BlockPos(1500 + index % 16 * 3, 104, 1500 + index / 16 * 3);
		Fixture fixture = new Fixture(name, pos, facing, metal);
		this.fixtures.add(fixture);

		for (int x : new int[] {-8, 8}) {
			for (int z : new int[] {-8, 8}) this.world.getChunkFromBlockCoords(pos.add(x, 0, z));
		}

		this.world.setBlockState(pos.down(), Blocks.STONE.getDefaultState(), 2);
		this.world.setBlockState(pos.offset(facing.getOpposite()), Blocks.STONE.getDefaultState(), 2);
	}

	private void verifyHeldIgnition() {
		ItemStack main = this.player.getHeldItemMainhand();
		ItemStack off = this.player.getHeldItemOffhand();
		boolean creative = this.player.capabilities.isCreativeMode;

		try {
			for (Fixture fixture : this.fixtures) {
				for (EnumHand hand : EnumHand.values()) {
					for (boolean creativeMode : new boolean[] {false, true}) {
						this.player.capabilities.isCreativeMode = creativeMode;
						ItemStack[] sources = {new ItemStack(Blocks.TORCH, 3),
							new ItemStack(block("candle_floor"), 3), new ItemStack(Items.FLINT_AND_STEEL)};

						for (ItemStack held : sources) {
							this.power(fixture, false);
							this.place(fixture, false);
							held.setStackDisplayName("Ignition source");
							if (held.getItem() == Items.FLINT_AND_STEEL) held.setItemDamage(7);
							ItemStack expected = held.copy();
							if (held.getItem() == Items.FLINT_AND_STEEL && !creativeMode) expected.setItemDamage(8);
							this.player.setHeldItem(hand, held);
							boolean handled = fixture.unlit.onBlockActivated(this.world, fixture.pos,
								this.world.getBlockState(fixture.pos), this.player, hand, held, fixture.facing, .5F, .5F, .5F);
							require(handled, "Ignition was refused: " + held, fixture);
							this.check(fixture, true, "Held item did not relight existing contents");
							require(ItemStack.areItemStacksEqual(expected, this.player.getHeldItem(hand)), "Ignition consumed or changed the source incorrectly", fixture);
							this.ignitionCases++;
						}
					}
				}
			}
		} finally {
			this.player.setHeldItem(EnumHand.MAIN_HAND, main);
			this.player.setHeldItem(EnumHand.OFF_HAND, off);
			this.player.capabilities.isCreativeMode = creative;
		}
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || ++this.ticks % 8 != 0) return;

		try {
			for (Fixture fixture : this.fixtures) {
				if (this.ticks == 8) {
					this.check(fixture, true, "New signal did not relight");
					this.power(fixture, false);
				} else if (this.ticks == 16) {
					this.check(fixture, true, "Removing power extinguished a flame");
					this.extinguish(fixture);
					this.power(fixture, true);
					this.power(fixture, false);
				} else if (this.ticks == 24) {
					this.check(fixture, false, "An expired pulse relit a flame");
					this.power(fixture, true);
				} else if (this.ticks == 32) {
					this.check(fixture, true, "Repeated signal did not relight");
					this.extinguish(fixture);
				} else if (this.ticks == 40) {
					this.check(fixture, true, "Extinguishing under existing power did not relight");
					this.place(fixture, false);
				} else if (this.ticks == 48) {
					this.check(fixture, true, "Placement under existing power did not relight");
					this.power(fixture, false);
				} else if (this.ticks == 56) {
					this.check(fixture, true, "Flame went out after removing power");
				}
			}

			if (this.ticks == 56) {
				Files.write(Paths.get("relighting-pass.properties"), ("status=PASS\nheld_ignition_cases=" + this.ignitionCases
					+ "\npowered_fixtures=" + this.fixtures.size() + "\nsignal_stages=7\n").getBytes(StandardCharsets.UTF_8));
				this.server.initiateShutdown();
			}
		} catch (Exception failure) {
			this.server.initiateShutdown();
			throw new IllegalStateException("Standard relighting probe failed", failure);
		}
	}

	private void extinguish(Fixture fixture) {
		ItemStack water = new ItemStack(Items.WATER_BUCKET);
		this.player.setHeldItem(EnumHand.MAIN_HAND, water);
		require(fixture.lit.onBlockActivated(this.world, fixture.pos, this.world.getBlockState(fixture.pos),
			this.player, EnumHand.MAIN_HAND, water, fixture.facing, .5F, .5F, .5F), "Bucket refused", fixture);
		this.check(fixture, false, "Bucket did not extinguish");
	}

	private void place(Fixture fixture, boolean lit) {
		this.world.setBlockToAir(fixture.pos);
		this.world.setBlockState(fixture.pos, (lit ? fixture.lit : fixture.unlit).getDefaultState()
			.withProperty(BlockHorizontal.FACING, fixture.facing), 3);
		if (fixture.metal != null) MetalVariantHelper.setMetal(this.world, fixture.pos, fixture.metal);
	}

	private void power(Fixture fixture, boolean on) {
		this.world.setBlockState(fixture.pos.up(), (on ? Blocks.REDSTONE_BLOCK : Blocks.AIR).getDefaultState(), 3);
	}

	private void check(Fixture fixture, boolean lit, String message) {
		IBlockState state = this.world.getBlockState(fixture.pos);
		require(state.getBlock() == (lit ? fixture.lit : fixture.unlit) && state.getValue(BlockHorizontal.FACING) == fixture.facing
			&& (fixture.metal == null || MetalVariantHelper.getMetal(this.world, fixture.pos) == fixture.metal), message, fixture);
	}

	private static Block block(String name) {
		return Block.REGISTRY.getObject(new ResourceLocation("ironagefurniture", "light_metal_ironage_" + name));
	}

	private static void require(boolean passed, String message, Fixture fixture) {
		if (!passed) throw new IllegalStateException(message + ": " + fixture.unlit.getRegistryName() + "/" + fixture.facing + "/" + fixture.metal);
	}

	private static final class Fixture {
		final Block lit, unlit;
		final BlockPos pos;
		final EnumFacing facing;
		final MetalVariant metal;

		Fixture(String name, BlockPos pos, EnumFacing facing, MetalVariant metal) {
			this.lit = block(name);
			this.unlit = block(name + "_unlit");
			this.pos = pos;
			this.facing = facing;
			this.metal = metal;
		}
	}
}
