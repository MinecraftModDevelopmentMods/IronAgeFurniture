package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.checkTank;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.lookup;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeFloor;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placePair;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeVessel;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.setFluid;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Exercise the published Fluiducts with Brewing valves and a barrel that needs a Servo to initiate flow. */
public final class ThermalDynamicsProbe {
	// Each transparent Fluiduct in ThermalDynamics_16 is followed by its opaque variant.
	private static final int BASIC = 0;
	private static final int HARDENED = 2;
	private static final int SIGNALUM = 4;
	private static final int SUPER_LAMINAR = 6;

	private final MinecraftServer server;
	private final WorldServer world;
	private final Runnable passed;
	private final TileEntity meadSource, meadStill, meadDuct;
	private final TileEntity rumStill, rumFoudre;
	private final TileEntity waterBarrel, waterFoudre;
	private final TileEntity spiritStill, spiritBarrel;
	private final FluidStack water = new FluidStack(FluidRegistry.WATER, 2000);
	private final FluidStack mead, rum;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		try {
			MinecraftForge.EVENT_BUS.register(new ThermalDynamicsProbe(server, passed));
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot configure Thermal Dynamics", failure);
		}
	}

	private ThermalDynamicsProbe(MinecraftServer server, Runnable passed) throws ReflectiveOperationException {
		this.server = server;
		this.world = server.worldServerForDimension(0);
		this.passed = passed;

		NBTTagCompound age = new NBTTagCompound();
		age.setInteger("FoudreAgeTicks", 432000);
		mead = new FluidStack(FluidRegistry.getFluid("ironagefurniture_mead"), 1751, age);

		NBTTagCompound spirit = new NBTTagCompound();
		spirit.setInteger("FoudreAgeTicks", 160000);
		spirit.setInteger("DistillationPasses", 3);
		rum = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 1750, spirit);

		BlockPos outlet = placePair(world, 8, false);
		meadSource = world.getTileEntity(outlet.west().north());
		meadStill = world.getTileEntity(outlet.south(5).down());
		setFluid(meadSource, "Tank", mead);
		meadDuct = connect(outlet, BASIC);

		outlet = placePair(world, 14, true);
		rumStill = world.getTileEntity(outlet.west().north());
		rumFoudre = world.getTileEntity(outlet.south(5).down());
		setFluid(rumStill, "OutputTank", rum);
		connect(outlet, SUPER_LAMINAR);

		placeFloor(world, 20);
		outlet = new BlockPos(21, 100, 9);
		waterBarrel = placeBarrel(outlet, water);
		placeVessel(world, outlet.south(5).down(), "foudre_wood_ironage_oak", EnumFacing.NORTH);
		waterFoudre = world.getTileEntity(outlet.south(5).down());
		attachServo(connect(outlet, HARDENED));

		placeFloor(world, 26);
		outlet = new BlockPos(27, 100, 9);
		placeVessel(world, outlet.west().north(), "pot_still_wood_ironage_oak", EnumFacing.SOUTH);
		spiritStill = world.getTileEntity(outlet.west().north());
		setFluid(spiritStill, "OutputTank", rum);
		spiritBarrel = placeBarrel(outlet.south(4), new FluidStack(rum, 15925));
		connect(outlet, SIGNALUM);
	}

	private TileEntity placeBarrel(BlockPos pos, FluidStack fluid) {
		world.setBlockState(pos, lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		TileEntity barrel = world.getTileEntity(pos);
		setFluid(barrel, "Tank", fluid);
		return barrel;
	}

	private TileEntity connect(BlockPos outlet, int type) {
		Block block = lookup("thermaldynamics:ThermalDynamics_16");
		ItemStack item = new ItemStack(block, 1, type);
		IBlockState state = block.getStateFromMeta(type);

		for (int offset = 1; offset <= 3; offset++) {
			BlockPos pos = outlet.south(offset);
			require(world.setBlockState(pos, state), "Cannot place " + type + " at " + pos);
			// The placement callback schedules the duct network calculation for the next tick.
			block.onBlockPlacedBy(world, pos, state, null, item);
		}

		return world.getTileEntity(outlet.south());
	}

	private static void attachServo(TileEntity duct) throws ReflectiveOperationException {
		Class<?> tile = Class.forName("cofh.thermaldynamics.duct.tiles.TileGrid");
		Class<?> attachment = Class.forName("cofh.thermaldynamics.duct.Attachment");
		Class<?> servo = Class.forName("cofh.thermaldynamics.duct.attachments.servo.ServoFluid");
		Class<?> mode = Class.forName("cofh.core.util.tileentity.IRedstoneControl$ControlMode");
		Object extractor = servo.getConstructor(tile, byte.class, int.class).newInstance(duct, (byte)EnumFacing.NORTH.ordinal(), 0);

		// Looking up every TileGrid method would load client-only texture classes on the server.
		try {
			boolean attached = (boolean)MethodHandles.publicLookup()
				.findVirtual(tile, "addAttachment", MethodType.methodType(boolean.class, attachment))
				.invoke(duct, extractor);
			require(attached, "Cannot attach Servo");
		} catch (Throwable failure) {
			throw new IllegalStateException("Cannot install Servo on Fluiduct", failure);
		}

		Class<?> control = Class.forName("cofh.core.util.tileentity.IRedstoneControl");
		require((boolean)control.getMethod("setControl", mode).invoke(extractor, mode.getField("DISABLED").get(null)),
			"Cannot disable Servo redstone control");
	}

	private static void open(TileEntity vessel, String valve) throws ReflectiveOperationException {
		vessel.getClass().getMethod(valve, boolean.class).invoke(vessel, true);
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ticks++;

		try {
			if (ticks == 10) {
				open(meadSource, "setOutletOpen");
				open(rumFoudre, "setInletOpen");
				open(rumStill, "setOutletOpen");
				open(waterFoudre, "setInletOpen");
				open(spiritStill, "setOutletOpen");
			}

			if (ticks == 100) {
				checkBlockedLines();
				open(meadStill, "setInletOpen");
			}

			if (ticks == 220) {
				checkTank(meadSource, "Tank", mead, 0);
				checkTank(meadStill, "InputTank", mead, mead.amount);
				checkTank(rumStill, "OutputTank", rum, 0);
				checkTank(rumFoudre, "Tank", rum, rum.amount);
				checkTank(waterBarrel, "Tank", water, 0);
				checkTank(waterFoudre, "Tank", water, water.amount);
				checkTank(spiritBarrel, "Tank", rum, rum.amount - 75);
				LogManager.getLogger().info("IAF THERMAL DYNAMICS PASSED: four Fluiducts, Servo, drink tags, blocked lines");
				passed.run();
			}
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot operate Brewing valves", failure);
		} finally {
			if (ticks == 220) {
				MinecraftForge.EVENT_BUS.unregister(this);
				server.initiateShutdown();
			}
		}
	}

	private void checkBlockedLines() {
		// With the inlet closed the entire batch should be in transit. A younger batch must wait.
		checkTank(meadSource, "Tank", mead, 0);
		checkTank(meadStill, "InputTank", mead, 0);
		IFluidHandler line = meadDuct.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.NORTH);
		require(mead.isFluidStackIdentical(line.getTankProperties()[0].getContents()), "Changed mead in blocked Fluiduct");
		FluidStack younger = mead.copy();
		younger.tag.setInteger("FoudreAgeTicks", 48000);
		require(line.fill(younger, false) == 0 && line.fill(younger, true) == 0, "Fluiduct mixed two ages of mead");

		// Only 75 mB fits in the barrel. Empty it to make room for the rest of the batch.
		checkTank(spiritStill, "OutputTank", rum, 0);
		checkTank(spiritBarrel, "Tank", rum, 16000);
		IFluidHandler barrel = spiritBarrel.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP);
		require(new FluidStack(rum, 16000).isFluidStackIdentical(barrel.drain(16000, true)), "Wrong barrel contents");
	}
}
