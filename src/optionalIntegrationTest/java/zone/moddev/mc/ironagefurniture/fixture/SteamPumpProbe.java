package zone.moddev.mc.ironagefurniture.fixture;

import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.checkTank;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.lookup;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeFloor;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.placeVessel;
import static zone.moddev.mc.ironagefurniture.fixture.Phase5StackProbe.require;

import org.apache.logging.log4j.LogManager;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** A single water source makes any loss or duplication measurable across the pump, pipes and inlet. */
final class SteamPumpProbe {
	private final MinecraftServer server;
	private final Runnable passed;
	private final TileEntity foudre;
	private final FluidTank tank;
	private final BlockPos pool;
	private final FluidStack water = new FluidStack(FluidRegistry.WATER, 1000);
	private int ticks;

	static void start(MinecraftServer server, boolean modern, Runnable passed) {
		try {
			MinecraftForge.EVENT_BUS.register(new SteamPumpProbe(server, modern, passed));
		} catch (ReflectiveOperationException failure) {
			throw new IllegalStateException("Cannot supply steam to the pump", failure);
		}
	}

	private SteamPumpProbe(MinecraftServer server, boolean modern, Runnable passed) throws ReflectiveOperationException {
		this.server = server;
		this.passed = passed;
		WorldServer world = server.worldServerForDimension(0);
		placeFloor(world, 20);

		BlockPos source = new BlockPos(21, 100, 9);
		// The pump searches around the foot of its intake, leaving the central block for pipe.
		pool = source.down().west();
		world.setBlockState(pool, Blocks.WATER.getDefaultState());
		placeVessel(world, source.south(5).down(), "foudre_wood_ironage_oak", EnumFacing.NORTH);
		foudre = world.getTileEntity(source.south(5).down());

		Block block = lookup(modern ? "basesteam:steam_pump" : "steamadvantage:steam_pump");
		world.setBlockState(source, block.getDefaultState());
		block.onBlockPlacedBy(world, source, world.getBlockState(source), FakePlayerFactory.getMinecraft(world),
			new ItemStack(block));
		Phase5StackProbe.placeAdvantagePipes(world, source, modern ? "basepower" : "poweradvantage");

		// Supply steam directly. The pump must find and collect the water itself.
		TileEntity pump = world.getTileEntity(source);
		String powerClass = modern ? "zone.moddev.mc.basesteam.init.Power" : "cyano.steamadvantage.init.Power";
		Object steam = Class.forName(powerClass).getField("steam_power").get(null);
		pump.getClass().getMethod("addEnergy", float.class, steam.getClass()).invoke(pump, 100F, steam);
		tank = (FluidTank)pump.getClass().getMethod("getTank").invoke(pump);
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		ticks++;

		if (ticks == 80) {
			require(server.worldServerForDimension(0).getBlockState(pool).getBlock() != Blocks.WATER,
				"Steam pump did not collect the source");
			require(water.isFluidStackIdentical(tank.getFluid()), "Steam pump lost water against a locked inlet");
			checkTank(foudre, "Tank", water, 0);

			try {
				foudre.getClass().getMethod("setInletOpen", boolean.class).invoke(foudre, true);
			} catch (ReflectiveOperationException failure) {
				throw new IllegalStateException("Cannot open foudre inlet", failure);
			}
		}

		if (ticks == 160) {
			require(tank.getFluidAmount() == 0, "Steam pump retained water after opening the inlet");
			checkTank(foudre, "Tank", water, water.amount);
			LogManager.getLogger().info("IAF STEAM PUMP PASSED: 1000 mB collected, retained while locked and delivered to foudre");
			passed.run();
			MinecraftForge.EVENT_BUS.unregister(this);
			server.initiateShutdown();
		}
	}
}
