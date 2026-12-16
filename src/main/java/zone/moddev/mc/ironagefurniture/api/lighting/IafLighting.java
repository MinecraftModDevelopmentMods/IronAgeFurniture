package zone.moddev.mc.ironagefurniture.api.lighting;

import zone.moddev.mc.ironagefurniture.BlockObjectHolder;
import zone.moddev.mc.ironagefurniture.api.MineralogyCompat;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/**
 * Resolves IAF's lighting variants and identifies items accepted by their interactions.
 * Definitions use suppliers because a linked variant may be registered later in startup.
 */
public final class IafLighting {

	public static final LightingFamily FAMILY = new LightingFamily();

	private static final LightVariant[] FLOOR_CANDLES = {
		LightVariant.SCONCE_FLOOR_CANDLE, LightVariant.SCONCE_FLOOR_CANDLE_TWO,
		LightVariant.SCONCE_FLOOR_CANDLE_THREE, LightVariant.SCONCE_FLOOR_CANDLE_FOUR
	};

	private static final LightVariant[] FLOOR_UNLIT_CANDLES = {
		LightVariant.SCONCE_FLOOR_CANDLE_UNLIT, LightVariant.SCONCE_FLOOR_CANDLE_TWO_UNLIT,
		LightVariant.SCONCE_FLOOR_CANDLE_THREE_UNLIT, LightVariant.SCONCE_FLOOR_CANDLE_FOUR_UNLIT
	};

	private static final LightVariant[] WALL_CANDLES = {
		LightVariant.SCONCE_WALL_CANDLE, LightVariant.SCONCE_WALL_CANDLE_TWO,
		LightVariant.SCONCE_WALL_CANDLE_THREE, LightVariant.SCONCE_WALL_CANDLE_FOUR
	};

	private static final LightVariant[] WALL_UNLIT_CANDLES = {
		LightVariant.SCONCE_WALL_CANDLE_UNLIT, LightVariant.SCONCE_WALL_CANDLE_TWO_UNLIT,
		LightVariant.SCONCE_WALL_CANDLE_THREE_UNLIT, LightVariant.SCONCE_WALL_CANDLE_FOUR_UNLIT
	};

	private static final LightVariant[] SIGNAL_LAMPS = {
		LightVariant.BLOCK_FLOOR_RED, LightVariant.BLOCK_FLOOR_RED_ONE, LightVariant.BLOCK_FLOOR_RED_TWO,
		LightVariant.BLOCK_FLOOR_RED_THREE, LightVariant.BLOCK_FLOOR_RED_FOUR, LightVariant.BLOCK_FLOOR_RED_FIVE,
		LightVariant.BLOCK_FLOOR_RED_SIX, LightVariant.BLOCK_FLOOR_RED_SEVEN, LightVariant.BLOCK_FLOOR_RED_EIGHT,
		LightVariant.BLOCK_FLOOR_RED_NINE, LightVariant.BLOCK_FLOOR_RED_TEN, LightVariant.BLOCK_FLOOR_RED_ELEVEN,
		LightVariant.BLOCK_FLOOR_RED_TWELVE, LightVariant.BLOCK_FLOOR_RED_THIRTEEN, LightVariant.BLOCK_FLOOR_RED_FOURTEEN,
		LightVariant.BLOCK_FLOOR_RED_FIFTEEN
	};

	private static final LightVariant[] FLOOR_SIGNAL_LAMPS = {
		LightVariant.SCONCE_FLOOR_RED, LightVariant.SCONCE_FLOOR_RED_ONE, LightVariant.SCONCE_FLOOR_RED_TWO,
		LightVariant.SCONCE_FLOOR_RED_THREE, LightVariant.SCONCE_FLOOR_RED_FOUR, LightVariant.SCONCE_FLOOR_RED_FIVE,
		LightVariant.SCONCE_FLOOR_RED_SIX, LightVariant.SCONCE_FLOOR_RED_SEVEN, LightVariant.SCONCE_FLOOR_RED_EIGHT,
		LightVariant.SCONCE_FLOOR_RED_NINE, LightVariant.SCONCE_FLOOR_RED_TEN, LightVariant.SCONCE_FLOOR_RED_ELEVEN,
		LightVariant.SCONCE_FLOOR_RED_TWELVE, LightVariant.SCONCE_FLOOR_RED_THIRTEEN, LightVariant.SCONCE_FLOOR_RED_FOURTEEN,
		LightVariant.SCONCE_FLOOR_RED_FIFTEEN
	};

	private static final LightVariant[] WALL_SIGNAL_LAMPS = {
		LightVariant.SCONCE_WALL_RED, LightVariant.SCONCE_WALL_RED_ONE, LightVariant.SCONCE_WALL_RED_TWO,
		LightVariant.SCONCE_WALL_RED_THREE, LightVariant.SCONCE_WALL_RED_FOUR, LightVariant.SCONCE_WALL_RED_FIVE,
		LightVariant.SCONCE_WALL_RED_SIX, LightVariant.SCONCE_WALL_RED_SEVEN, LightVariant.SCONCE_WALL_RED_EIGHT,
		LightVariant.SCONCE_WALL_RED_NINE, LightVariant.SCONCE_WALL_RED_TEN, LightVariant.SCONCE_WALL_RED_ELEVEN,
		LightVariant.SCONCE_WALL_RED_TWELVE, LightVariant.SCONCE_WALL_RED_THIRTEEN, LightVariant.SCONCE_WALL_RED_FOURTEEN,
		LightVariant.SCONCE_WALL_RED_FIFTEEN
	};

	static {
		FAMILY.bind(LightVariant.SCONCE_FLOOR_EMPTY, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_empty_iron);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_GLOW, () -> BlockObjectHolder.light_metal_ironage_block_floor_glow_clear);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_LAVA, () -> BlockObjectHolder.light_metal_ironage_block_floor_lava_clear);
		FAMILY.bind(LightVariant.CANDLE_FLOOR, () -> BlockObjectHolder.light_metal_ironage_candle_floor);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear);
		FAMILY.bind(LightVariant.SCONCE_WALL_EMPTY, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_empty_iron);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_GLOW, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_glow_iron);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_TORCH, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_torch_iron);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_LAVA, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_lava_iron);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_REDTORCH, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_redtorch_iron);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_CANDLE, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_candle_iron);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_ROCKSALT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_rocksalt_iron);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_TORCH_TWIN, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_torch_iron_twin);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_TORCH_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_torch_iron_unlit);
		FAMILY.bind(LightVariant.SCONCE_WALL_GLOW, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_glow_iron);
		FAMILY.bind(LightVariant.SCONCE_WALL_TORCH, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_torch_iron);
		FAMILY.bind(LightVariant.SCONCE_WALL_LAVA, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_lava_iron);
		FAMILY.bind(LightVariant.SCONCE_WALL_TORCH_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_torch_iron_unlit);
		FAMILY.bind(LightVariant.SCONCE_WALL_REDTORCH, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_redtorch_iron);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron);
		FAMILY.bind(LightVariant.SCONCE_WALL_CANDLE, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_candle_iron);
		FAMILY.bind(LightVariant.SCONCE_WALL_ROCKSALT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_rocksalt_iron);
		FAMILY.bind(LightVariant.CANDLE_WALL, () -> BlockObjectHolder.light_metal_ironage_candle_wall);
		FAMILY.bind(LightVariant.CANDLE_FLOOR_UNLIT, () -> BlockObjectHolder.light_metal_ironage_candle_floor_unlit);
		FAMILY.bind(LightVariant.CANDLE_WALL_UNLIT, () -> BlockObjectHolder.light_metal_ironage_candle_wall_unlit);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_ONE, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_one);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_TWO, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_two);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_THREE, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_three);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_FOUR, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_four);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_FIVE, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_five);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_SIX, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_six);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_SEVEN, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_seven);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_EIGHT, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_eight);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_NINE, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_nine);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_TEN, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_ten);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_ELEVEN, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_eleven);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_TWELVE, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_twelve);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_THIRTEEN, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_thirteen);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_FOURTEEN, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_fourteen);
		FAMILY.bind(LightVariant.BLOCK_FLOOR_RED_FIFTEEN, () -> BlockObjectHolder.light_metal_ironage_block_floor_red_clear_fifteen);
		FAMILY.bind(LightVariant.SCONCE_WALL_CANDLE_TWO, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_candle_iron_two);
		FAMILY.bind(LightVariant.SCONCE_WALL_CANDLE_TWO_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_candle_iron_two_unlit);
		FAMILY.bind(LightVariant.SCONCE_WALL_CANDLE_THREE, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_candle_iron_three);
		FAMILY.bind(LightVariant.SCONCE_WALL_CANDLE_THREE_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_candle_iron_three_unlit);
		FAMILY.bind(LightVariant.SCONCE_WALL_CANDLE_FOUR, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_candle_iron_four);
		FAMILY.bind(LightVariant.SCONCE_WALL_CANDLE_FOUR_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_candle_iron_four_unlit);
		FAMILY.bind(LightVariant.SCONCE_WALL_CANDLE_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_candle_iron_unlit);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_CANDLE_TWO, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_candle_iron_two);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_CANDLE_TWO_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_candle_iron_two_unlit);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_CANDLE_THREE, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_candle_iron_three);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_CANDLE_THREE_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_candle_iron_three_unlit);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_CANDLE_FOUR, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_candle_iron_four);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_CANDLE_FOUR_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_candle_iron_four_unlit);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_CANDLE_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_candle_iron_unlit);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_ONE, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_one);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_TWO, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_two);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_THREE, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_three);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_FOUR, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_four);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_FIVE, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_five);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_SIX, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_six);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_SEVEN, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_seven);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_EIGHT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_eight);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_NINE, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_nine);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_TEN, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_ten);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_ELEVEN, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_eleven);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_TWELVE, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_twelve);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_THIRTEEN, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_thirteen);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_FOURTEEN, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_fourteen);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_RED_FIFTEEN, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_red_iron_fifteen);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_REDTORCH_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_redtorch_iron_unlit);
		FAMILY.bind(LightVariant.SCONCE_WALL_REDTORCH_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_redtorch_iron_unlit);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_ONE, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_one);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_TWO, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_two);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_THREE, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_three);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_FOUR, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_four);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_FIVE, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_five);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_SIX, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_six);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_SEVEN, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_seven);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_EIGHT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_eight);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_NINE, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_nine);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_TEN, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_ten);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_ELEVEN, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_eleven);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_TWELVE, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_twelve);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_THIRTEEN, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_thirteen);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_FOURTEEN, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_fourteen);
		FAMILY.bind(LightVariant.SCONCE_WALL_RED_FIFTEEN, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_red_iron_fifteen);
		FAMILY.bind(LightVariant.SCONCE_WALL_TORCH_TWIN, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_torch_iron_twin);
		FAMILY.bind(LightVariant.SCONCE_FLOOR_TORCH_TWIN_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_floor_torch_iron_twin_unlit);
		FAMILY.bind(LightVariant.SCONCE_WALL_TORCH_TWIN_UNLIT, () -> BlockObjectHolder.light_metal_ironage_sconce_wall_torch_iron_twin_unlit);
		FAMILY.bind(LightVariant.ROCK_SALT, MineralogyCompat::getRockSaltLampBlock);
	}

	private IafLighting() {
	}

	public static Block block(LightVariant variant) {
		return FAMILY.get(variant);
	}

	public static Block floorCandles(int count, boolean lit) {
		return block((lit ? FLOOR_CANDLES : FLOOR_UNLIT_CANDLES)[count - 1]);
	}

	public static Block wallCandles(int count, boolean lit) {
		return block((lit ? WALL_CANDLES : WALL_UNLIT_CANDLES)[count - 1]);
	}

	public static Block signalLamp(int level) {
		return block(SIGNAL_LAMPS[level]);
	}

	public static Block floorSignalLamp(int level) {
		return block(FLOOR_SIGNAL_LAMPS[level]);
	}

	public static Block wallSignalLamp(int level) {
		return block(WALL_SIGNAL_LAMPS[level]);
	}


	public static boolean isHolder(ItemStack stack) {
		return FAMILY.matches(stack, LightVariant.SCONCE_FLOOR_EMPTY)
			|| FAMILY.matches(stack, LightVariant.SCONCE_WALL_EMPTY);
	}

	public static boolean isLightSource(ItemStack stack) {
		return LightDefinition.matches(stack, Blocks.TORCH)
			|| LightDefinition.matches(stack, Blocks.REDSTONE_TORCH)
			|| FAMILY.matches(stack, LightVariant.CANDLE_FLOOR)
			|| FAMILY.matches(stack, LightVariant.BLOCK_FLOOR_GLOW)
			|| FAMILY.matches(stack, LightVariant.BLOCK_FLOOR_LAVA)
			|| FAMILY.matches(stack, LightVariant.BLOCK_FLOOR_RED)
			|| FAMILY.matches(stack, LightVariant.ROCK_SALT);
	}

	/** Identifies lit torches and candles that can ignite another light without being consumed. */
	public static boolean isFlameIgniter(ItemStack stack) {
		return LightDefinition.matches(stack, Blocks.TORCH)
			|| FAMILY.matches(stack, LightVariant.CANDLE_FLOOR);
	}
}
