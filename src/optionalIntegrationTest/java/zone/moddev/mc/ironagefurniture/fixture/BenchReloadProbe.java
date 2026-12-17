package zone.moddev.mc.ironagefurniture.fixture;

import org.apache.logging.log4j.LogManager;

import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.ConnectedBenchBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.BenchType;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.PaddedBenchColourHelper;

import net.minecraft.block.state.IBlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Checks a disposable copy of the reported save after normal chunk-load callbacks have run. */
public final class BenchReloadProbe {

	private final MinecraftServer server;
	private final WorldServer world;
	private int ticks;

	private BenchReloadProbe(MinecraftServer server) {
		this.server = server;
		this.world = server.worldServerForDimension(0);
		for (int x = 136; x <= 146; x++) {
			for (int z = -1322; z <= -1314; z++) this.world.getChunkFromBlockCoords(new BlockPos(x, 4, z));
		}
		LogManager.getLogger().info("BENCH RELOAD before queued repair: {}", this.world.getBlockState(new BlockPos(140, 4, -1315)));
	}

	static void start(MinecraftServer server) {
		FMLCommonHandler.instance().bus().register(new BenchReloadProbe(server));
	}

	@SubscribeEvent
	public void tick(TickEvent.WorldTickEvent event) {
		if (event.world != this.world || event.phase != TickEvent.Phase.END || ++this.ticks < 5) return;
		FMLCommonHandler.instance().bus().unregister(this);

		try {
			String[] styles = {"bench_padded_single", "bench_back_padded_single", "bench_single", "bench_back_single"};
			for (int row = 0; row < styles.length; row++) {
				for (int x = 140; x <= 143; x++) {
					BlockPos pos = new BlockPos(x, 4, -1315 - row * 2);
					IBlockState state = this.world.getBlockState(pos);
					BenchType expected = x == 140 ? BenchType.LEFT : x == 143 ? BenchType.RIGHT : BenchType.MIDDLE;
					require(state.getBlock().getRegistryName().toString().equals("ironagefurniture:chair_wood_ironage_" + styles[row] + "_oak"), "Bench identity changed at " + pos);
					require(state.getValue(ChairBlock.FACING) == EnumFacing.NORTH && state.getValue(ConnectedBenchBlock.TYPE) == expected, "Wrong saved join at " + pos + ": " + state);
					if (row < 2) require(PaddedBenchColourHelper.getColour(this.world, pos) == PaddedBenchColour.LIME, "Saved lime upholstery changed at " + pos);
				}
			}
			LogManager.getLogger().info("IAF BENCH RELOAD PASSED: all sixteen saved bench pieces, exposed end repaired, identities/facings/colours retained");
		} finally {
			this.server.initiateShutdown();
		}
	}

	private static void require(boolean condition, String message) {
		if (!condition) throw new IllegalStateException(message);
	}
}
