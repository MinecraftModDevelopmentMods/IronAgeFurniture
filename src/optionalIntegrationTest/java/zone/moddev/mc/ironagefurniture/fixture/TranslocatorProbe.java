package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.amount;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.checkTank;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.lookup;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeFloor;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeVessel;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.setFluid;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Two plates occupy the same gap. The raised plate pulls and the recessed plate receives. */
public final class TranslocatorProbe {
	private final MinecraftServer server;
	private final WorldServer world;
	private final Runnable passed;
	private final TileEntity meadSource, meadStill, rumStill, rumFoudre, spiritStill, barrel;
	private final TileEntity waterBarrel, waterFoudre;
	private final FluidStack mead, rum, water;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		try {
			MinecraftForge.EVENT_BUS.register(new TranslocatorProbe(server, passed));
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot configure Translocator", failure);
		}
	}

	private TranslocatorProbe(MinecraftServer server, Runnable passed) throws ReflectiveOperationException {
		this.server = server;
		this.world = server.worldServerForDimension(0);
		EntityPlayer player = FakePlayerFactory.getMinecraft(world);
		this.passed = passed;

		NBTTagCompound age = new NBTTagCompound();
		age.setInteger("FoudreAgeTicks", 432000);
		mead = new FluidStack(FluidRegistry.getFluid("ironagefurniture_mead"), 1751, age);

		NBTTagCompound spirit = new NBTTagCompound();
		spirit.setInteger("FoudreAgeTicks", 160000);
		spirit.setInteger("DistillationPasses", 3);
		rum = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 1250, spirit);

		water = new FluidStack(FluidRegistry.WATER, 3150);

		// Lower outlets and upper inlets line up with the receiving vessel one step down.
		BlockPos gap = new BlockPos(9, 100, 12);
		placeFloor(world, 8);
		meadSource = vessel(gap, "foudre", true);
		meadStill = vessel(gap, "pot_still", false);
		setFluid(meadSource, "Tank", mead);
		connect(world, gap, player, false);

		gap = gap.east(6);
		placeFloor(world, 14);
		rumStill = vessel(gap, "pot_still", true);
		rumFoudre = vessel(gap, "foudre", false);
		setFluid(rumStill, "OutputTank", rum);
		connect(world, gap, player, true);

		gap = gap.east(6);
		placeFloor(world, 20);
		spiritStill = vessel(gap, "pot_still", true);
		barrel = barrel(gap.south());
		setFluid(spiritStill, "OutputTank", rum);
		setFluid(barrel, "Tank", new FluidStack(rum, 15925));
		connect(world, gap, player, false);

		gap = gap.east(6);
		placeFloor(world, 26);
		waterBarrel = barrel(gap.north());
		waterFoudre = vessel(gap, "foudre", false);
		setFluid(waterBarrel, "Tank", water);
		connect(world, gap, player, false);
	}

	private TileEntity vessel(BlockPos gap, String type, boolean source) {
		BlockPos base = source ? gap.north(2).west() : gap.south(2).down();
		placeVessel(world, base, type + "_wood_ironage_oak", source ? EnumFacing.SOUTH : EnumFacing.NORTH);
		return world.getTileEntity(base);
	}

	private TileEntity barrel(BlockPos pos) {
		world.setBlockState(pos, lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		return world.getTileEntity(pos);
	}

	static void connect(WorldServer world, BlockPos gap, EntityPlayer player, boolean fast) throws ReflectiveOperationException {
		Block block = lookup("translocator:translocator");
		for (EnumFacing side : new EnumFacing[] { EnumFacing.NORTH, EnumFacing.SOUTH }) {
			ItemStack plate = new ItemStack(block, 1, 1);
			EnumActionResult result = plate.getItem().onItemUse(plate, player, world, gap.offset(side),
				EnumHand.MAIN_HAND, side.getOpposite(), 0.5F, 0.5F, 0.5F);
			require(result == EnumActionResult.SUCCESS, "Cannot attach " + side + " plate at " + gap);
		}

		TileEntity tile = world.getTileEntity(gap);
		Object[] plates = (Object[])tile.getClass().getField("attachments").get(tile);
		// Empty-hand activation of the centre retracts the destination plate.
		ItemStack held = player.getHeldItemMainhand();
		try {
			player.setHeldItem(EnumHand.MAIN_HAND, null);
			activate(plates[EnumFacing.SOUTH.ordinal()], player);
			if (fast) {
				player.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(Items.GLOWSTONE_DUST));
				activate(plates[EnumFacing.NORTH.ordinal()], player);
			}
		} finally {
			player.setHeldItem(EnumHand.MAIN_HAND, held);
		}
	}

	private static void activate(Object plate, EntityPlayer player) throws ReflectiveOperationException {
		require(plate != null && (boolean)plate.getClass().getMethod("activate", EntityPlayer.class, int.class)
			.invoke(plate, player, 1), "Translocator plate did not respond");
	}

	private static void open(TileEntity vessel, String valve) throws ReflectiveOperationException {
		vessel.getClass().getMethod("set" + valve + "Open", boolean.class).invoke(vessel, true);
		require((boolean)vessel.getClass().getMethod("is" + valve + "Open").invoke(vessel),
			"Cannot open " + valve + " at " + vessel.getPos());
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ticks++;

		try {
			if (ticks == 10) {
				open(meadSource, "Outlet");
				open(rumFoudre, "Inlet");
				open(rumStill, "Outlet");
				open(spiritStill, "Outlet");
				open(waterFoudre, "Inlet");
			}

			if (ticks == 11) {
				checkTank(rumFoudre, "Tank", rum, 1000);
				checkTank(waterFoudre, "Tank", water, 100);
			}

			if (ticks == 50) {
				checkTank(meadSource, "Tank", mead, mead.amount);
				checkTank(meadStill, "InputTank", mead, 0);
				open(meadStill, "Inlet");
				checkTank(barrel, "Tank", rum, 16000);
				checkTank(spiritStill, "OutputTank", rum, rum.amount - 75);
			}

			if (ticks > 50) {
				int received = amount(meadStill, "InputTank");
				require(received + amount(meadSource, "Tank") == mead.amount, "Mead volume changed in transit");
				if (received < mead.amount && ticks < 120) return;

				checkTank(meadSource, "Tank", mead, 0);
				checkTank(meadStill, "InputTank", mead, mead.amount);
				checkTank(rumStill, "OutputTank", rum, 0);
				checkTank(rumFoudre, "Tank", rum, rum.amount);
				checkTank(spiritStill, "OutputTank", rum, rum.amount - 75);
				checkTank(barrel, "Tank", rum, 16000);
				checkTank(waterBarrel, "Tank", water, 0);
				checkTank(waterFoudre, "Tank", water, water.amount);
				LogManager.getLogger().info("IAF TRANSLOCATORS PASSED: water, tagged mead and rum, glowstone, closed inlet, partial fill");
				passed.run();
				MinecraftForge.EVENT_BUS.unregister(this);
				server.initiateShutdown();
			}
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot operate translocators", failure);
		}
	}
}
