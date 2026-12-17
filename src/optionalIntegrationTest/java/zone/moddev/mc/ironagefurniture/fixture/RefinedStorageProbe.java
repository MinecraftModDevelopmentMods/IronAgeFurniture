package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.amount;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.checkTank;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.lookup;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeFloor;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placePair;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeVessel;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.setFluid;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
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
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.items.IItemHandlerModifiable;

/** An importer can empty the source while the destination is closed. Count the network tank too. */
final class RefinedStorageProbe {
	private final MinecraftServer server;
	private final Runnable passed;
	private final TileEntity foudre, still, rumSource, rumSink, barrel, waterSink;
	private final TileEntity meadStorage, rumStorage, waterStorage;
	private final FluidStack mead, rum, water;
	private int ticks;

	static void start(MinecraftServer server, Runnable passed) {
		try {
			MinecraftForge.EVENT_BUS.register(new RefinedStorageProbe(server, passed));
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot configure Refined Storage", failure);
		}
	}

	private RefinedStorageProbe(MinecraftServer server, Runnable passed) throws ReflectiveOperationException {
		this.server = server;
		this.passed = passed;
		WorldServer world = server.worldServerForDimension(0);

		NBTTagCompound age = new NBTTagCompound();
		age.setInteger("FoudreAgeTicks", 432000);
		mead = new FluidStack(FluidRegistry.getFluid("ironagefurniture_mead"), 3751, age);

		NBTTagCompound spirit = new NBTTagCompound();
		spirit.setInteger("FoudreAgeTicks", 160000);
		spirit.setInteger("DistillationPasses", 3);
		rum = new FluidStack(FluidRegistry.getFluid("ironagefurniture_rum"), 2250, spirit);

		BlockPos outlet = placePair(world, 8, false);
		foudre = world.getTileEntity(outlet.north().west());
		still = world.getTileEntity(outlet.south(5).down());
		setFluid(foudre, "Tank", mead);
		checkMismatchedNodes(world, outlet);
		meadStorage = connect(world, outlet, mead);

		outlet = placePair(world, 14, true);
		rumSource = world.getTileEntity(outlet.north().west());
		rumSink = world.getTileEntity(outlet.south(5).down());
		setFluid(rumSource, "OutputTank", rum);
		rumStorage = connect(world, outlet, rum);

		placeFloor(world, 20);
		outlet = new BlockPos(21, 100, 9);
		world.setBlockState(outlet, lookup("ironagefurniture:barrel_wood_ironage_oak").getDefaultState());
		barrel = world.getTileEntity(outlet);
		water = new FluidStack(FluidRegistry.WATER, 3000);
		setFluid(barrel, "Tank", water);
		placeVessel(world, outlet.south(5).down(), "foudre_wood_ironage_oak", EnumFacing.NORTH);
		waterSink = world.getTileEntity(outlet.south(5).down());
		setFluid(waterSink, "Tank", new FluidStack(water, 127925));
		waterStorage = connect(world, outlet, water);
	}

	private void checkMismatchedNodes(WorldServer world, BlockPos outlet) throws ReflectiveOperationException {
		BlockPos pos = outlet.south();
		TileEntity exporter = place(world, pos, "exporter", 0);
		configure(exporter, EnumFacing.NORTH);
		require(!hasOutlet(), "An exporter cannot pull from a vessel");
		world.setBlockToAir(pos);

		TileEntity importer = place(world, pos, "importer", 0);
		importer.getClass().getMethod("setDirection", EnumFacing.class).invoke(importer, EnumFacing.NORTH);
		require(!hasOutlet(), "An item importer opened a fluid port");
		configure(importer, EnumFacing.SOUTH);
		require(!hasOutlet(), "An importer facing away opened a fluid port");
		world.setBlockToAir(pos);
	}

	private boolean hasOutlet() throws ReflectiveOperationException {
		return (boolean)foudre.getClass().getMethod("hasConnectedOutlet").invoke(foudre);
	}

	static TileEntity connect(WorldServer world, BlockPos source, FluidStack fluid) throws ReflectiveOperationException {
		BlockPos controller = source.south(2);
		TileEntity importer = place(world, source.south(), "importer", 0);
		TileEntity exporter = place(world, source.south(3), "exporter", 0);
		TileEntity storage = place(world, controller.east(), "fluid_storage", 0);

		configure(importer, EnumFacing.NORTH);
		configure(exporter, EnumFacing.SOUTH);

		ItemStack filter;
		if (fluid.getFluid() == FluidRegistry.WATER) {
			filter = new ItemStack(Items.WATER_BUCKET);
		} else {
			filter = new ItemStack(Item.getByNameOrId("ironagebrewing:fluid_bottle"));
			int filled = filter.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null)
				.fill(new FluidStack(fluid, 250), true);
			require(filled == 250, "Could not bottle the filter sample");
		}

		Object filters = exporter.getClass().getMethod("getFilterInventory").invoke(exporter);
		((IItemHandlerModifiable)filters).setStackInSlot(0, filter);
		place(world, controller, "controller", 1);
		return storage;
	}

	private static TileEntity place(WorldServer world, BlockPos pos, String name, int meta) {
		Block block = lookup("refinedstorage:" + name);
		require(world.setBlockState(pos, block.getStateFromMeta(meta)), "Cannot place " + name);
		return world.getTileEntity(pos);
	}

	private static void configure(TileEntity node, EnumFacing facing) throws ReflectiveOperationException {
		node.getClass().getMethod("setDirection", EnumFacing.class).invoke(node, facing);
		node.getClass().getMethod("setType", int.class).invoke(node, 1);
	}

	private static void open(TileEntity vessel, String valve) throws ReflectiveOperationException {
		vessel.getClass().getMethod("set" + valve + "Open", boolean.class).invoke(vessel, true);
		require((boolean)vessel.getClass().getMethod("is" + valve + "Open").invoke(vessel),
			"Cannot open " + valve + " at " + vessel.getPos());
	}

	static int stored(TileEntity storage) {
		return storage.writeToNBT(new NBTTagCompound()).getCompoundTag("Storage").getInteger("Stored");
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ticks++;

		try {
			if (ticks == 15) {
				open(foudre, "Outlet");
				open(rumSource, "Outlet");
				open(rumSink, "Inlet");
				open(waterSink, "Inlet");
			}

			require(amount(foudre, "Tank") + stored(meadStorage) + amount(still, "InputTank") == mead.amount,
				"Mead volume changed in transit");

			if (ticks == 100) {
				checkTank(still, "InputTank", mead, 0);
				require(stored(meadStorage) > 0, "No mead imported with the still locked");
				open(still, "Inlet");
			}

			if (ticks == 225) {
				checkTank(foudre, "Tank", mead, 0);
				checkTank(still, "InputTank", mead, mead.amount);
				checkTank(rumSource, "OutputTank", rum, 0);
				checkTank(rumSink, "Tank", rum, rum.amount);
				checkTank(barrel, "Tank", water, 0);
				checkTank(waterSink, "Tank", water, 128000);
				require(stored(meadStorage) == 0 && stored(rumStorage) == 0, "Drink left in network");
				require(stored(waterStorage) == water.amount - 75, "Water volume changed after partial fill");

				LogManager.getLogger().info("IAF REFINED STORAGE PASSED: tagged mead and rum, closed inlet, partial water fill and stored remainder");
				passed.run();
				MinecraftForge.EVENT_BUS.unregister(this);
				server.initiateShutdown();
			}
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot operate brewing valves", failure);
		}
	}
}
