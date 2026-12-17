package zone.moddev.mc.ironagefurniture.fixture;

import java.util.List;
import java.util.Random;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;

/** Checks registered candle interactions and support-loss drops in disposable packaged worlds. */
public final class CandleBehaviourProbe {

	private CandleBehaviourProbe() { }

	public static void verify(MinecraftServer server) {
		WorldServer world = server.worldServerForDimension(0);
		EntityPlayerMP player = FakePlayerFactory.getMinecraft(world);
		boolean creative = player.capabilities.isCreativeMode;
		ItemStack previous = player.getHeldItemMainhand();
		BlockPos pos = new BlockPos(236, 110, 236);
		Item candle = Item.getItemFromBlock(block("floor"));
		int cases = 0;

		try {
			for (boolean wall : new boolean[] {false, true}) {
				Block lit = block(wall ? "wall" : "floor");
				Block unlit = block(wall ? "wall_unlit" : "floor_unlit");

				for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
					prepare(world, pos);
					IBlockState litState = lit.getDefaultState().withProperty(BlockHorizontal.FACING, facing);
					IBlockState unlitState = unlit.getDefaultState().withProperty(BlockHorizontal.FACING, facing);
					world.setBlockState(pos, litState, 2);
					ItemStack water = new ItemStack(Items.WATER_BUCKET);
					require(click(lit, world, pos, player, water), "Water did not extinguish candle");
					require(world.getBlockState(pos).equals(unlitState) && water.stackSize == 1, "Extinguishing changed facing or bucket");
					require(click(unlit, world, pos, player, water), "Unlit water interaction changed");
					require(!click(unlit, world, pos, player, new ItemStack(Items.STICK)), "Unrelated item was handled");
					require(!click(unlit, world, pos, player, null), "Empty-hand ignition was handled");
					ItemStack torch = new ItemStack(Blocks.TORCH, 3);
					require(click(unlit, world, pos, player, torch) && world.getBlockState(pos).equals(litState)
						&& torch.stackSize == 3, "Torch did not relight the candle without consumption");
					require(click(lit, world, pos, player, water), "Could not reset torch-lit candle");
					cases++;

					for (boolean creativeMode : new boolean[] {false, true}) {
						player.capabilities.isCreativeMode = creativeMode;
						world.setBlockState(pos, unlitState, 2);
						ItemStack tool = new ItemStack(Items.FLINT_AND_STEEL);
						require(click(unlit, world, pos, player, tool), "Flint and steel was not handled");
						require(world.getBlockState(pos).equals(litState) && tool.getItemDamage() == (creativeMode ? 0 : 1), "Ignition lost facing or wrong tool damage");
						world.setBlockState(pos, unlitState, 2);
						ItemStack heldCandle = new ItemStack(candle, 3);
						require(click(unlit, world, pos, player, heldCandle), "Lit candle was not handled");
						require(world.getBlockState(pos).equals(litState) && heldCandle.stackSize == 3, "Lit candle ignition consumed item or lost facing");
						cases++;
					}

					player.capabilities.isCreativeMode = false;
					world.setBlockState(pos, unlitState, 2);
					world.setBlockState(pos.up(), Blocks.REDSTONE_BLOCK.getDefaultState(), 3);
					unlit.neighborChanged(unlitState, world, pos, Blocks.REDSTONE_BLOCK);
					require(unlit.tickRate(world) == 2 && world.isUpdateScheduled(pos, unlit), "Powered candle no longer schedules after two ticks");
					unlit.updateTick(world, pos, unlitState, new Random(1));
					require(world.getBlockState(pos).equals(litState), "Power did not ignite candle with the same facing");
					cases++;

					for (Block variant : new Block[] {lit, unlit}) {
						prepare(world, pos);
						IBlockState state = variant.getDefaultState().withProperty(BlockHorizontal.FACING, facing);
						world.setBlockState(pos, state, 2);
						List<ItemStack> drops = variant.getDrops(world, pos, state, 0);
						require(drops.size() == 1 && drops.get(0).getItem() == candle && drops.get(0).stackSize == 1, "Wrong public candle drop");
						BlockPos support = wall ? pos.offset(facing.getOpposite()) : pos.down();
						world.setBlockToAir(support);
						require(world.isAirBlock(pos), "Unsupported candle remained placed");
						List<EntityItem> entities = world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(pos).expandXyz(2), entity -> !entity.isDead);
						require(entities.size() == 1 && entities.get(0).getEntityItem().getItem() == candle
							&& entities.get(0).getEntityItem().stackSize == 1, "Support loss lost or duplicated candle");
						cases++;
					}

					prepare(world, pos);
					for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
						IBlockState placed = block("floor").getStateForPlacement(world, pos, side, .5F, .5F, .5F, 0, player, new ItemStack(candle));
						require(placed.getBlock() == block("wall") && placed.getValue(BlockHorizontal.FACING) == side, "Wall placement changed");
					}
					world.setBlockState(pos.down(), Blocks.OAK_FENCE.getDefaultState(), 2);
					require(block("floor").canPlaceBlockAt(world, pos), "Fence support changed");
					IBlockState placed = block("floor").getStateForPlacement(world, pos, EnumFacing.UP, .5F, .5F, .5F, 0, player, new ItemStack(candle));
					require(placed.getBlock() == block("floor") && placed.getValue(BlockHorizontal.FACING) == player.getHorizontalFacing(), "Floor placement changed");
					cases++;
				}
			}
		} finally {
			prepare(world, pos);
			player.capabilities.isCreativeMode = creative;
			player.setHeldItem(EnumHand.MAIN_HAND, previous);
		}

		LogManager.getLogger("iaf-optional-probe").info("IAF CANDLE BEHAVIOUR PASSED: {} cases", cases);
	}

	private static Block block(String variant) {
		return Block.REGISTRY.getObject(new ResourceLocation("ironagefurniture", "light_metal_ironage_candle_" + variant));
	}

	private static void prepare(WorldServer world, BlockPos pos) {
		world.setBlockToAir(pos);
		world.setBlockToAir(pos.up());
		world.setBlockState(pos.down(), Blocks.STONE.getDefaultState(), 2);

		for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
			world.setBlockState(pos.offset(side), Blocks.STONE.getDefaultState(), 2);
		}

		world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(pos).expandXyz(2)).forEach(EntityItem::setDead);
	}

	private static boolean click(Block block, WorldServer world, BlockPos pos, EntityPlayerMP player, ItemStack held) {
		player.setHeldItem(EnumHand.MAIN_HAND, held);
		return block.onBlockActivated(world, pos, world.getBlockState(pos), player, EnumHand.MAIN_HAND, held, EnumFacing.UP, .5F, .5F, .5F);
	}

	private static void require(boolean condition, String message) {
		if (!condition) throw new IllegalStateException(message);
	}
}
