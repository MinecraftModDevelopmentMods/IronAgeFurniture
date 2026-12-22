package zone.moddev.mc.ironagefurniture;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class IronAgeFurnitureConfiguration {

	public static boolean GENERATE_CLASSIC_CHAIRS = true;
	public static boolean GENERATE_DINING_CHAIRS = true;
	public static boolean GENERATE_WINGBACK_CHAIRS = true;
	public static boolean GENERATE_THRONES = true;
	public static boolean GENERATE_CANOPY_BEDS = true;
	public static boolean GENERATE_WOOD_BEDS = true;
	public static boolean GENERATE_SHIELD_CHAIRS = true;
	public static boolean GENERATE_SHORT_STOOLS = true;
	public static boolean GENERATE_TALL_STOOLS = true;
	public static boolean GENERATE_WOOD_BENCHES = true;
	public static boolean GENERATE_LIGHTS = true;
	public static boolean GENERATE_SCONCES = true;
	public static boolean GENERATE_GLOW_LAMPS = true;
	public static boolean GENERATE_LAVA_LAMPS = true;
	public static boolean GENERATE_REDSTONE_LAMPS = true;
	public static boolean GENERATE_CANDLES = true;
	public static boolean CFM_CONVERSION_RECIPES = true;
	public static boolean FORCE_CFM_CHAIR_CONVERSION = false;
	public static boolean FORCE_CFM_FURNITURE_CONVERSION = false;
	public static boolean VANILLA_FOOD_SURFACES = true;
	public static boolean GENERATE_DINING_TABLES = true;
	public static boolean GENERATE_LOW_TABLES = true;
	public static boolean GENERATE_WALL_SHELVES = true;
	public static boolean GENERATE_CABINETS = true;
	public static boolean GENERATE_HALF_CABINETS = true;
	public static boolean GENERATE_BEDSIDE_CABINETS = true;
	public static boolean GENERATE_DRAWER_UNITS = true;
	public static boolean GENERATE_STORAGE_BENCHES = true;
	public static boolean GENERATE_TOOL_RACKS = true;
	public static boolean GENERATE_CRATES = true;
	public static boolean GENERATE_BARRELS = true;
	public static boolean GENERATE_SIDE_BARRELS = true;
	public static boolean GENERATE_BOTTLE_RACKS = true;
	public static boolean GENERATE_SHELVING_UNITS = true;
	public static boolean GENERATE_GLASS_VASES = true;
	public static boolean INTEGRATION_BASEMETALS = true;
	public static boolean INTEGRATION_MINERALOGY = true;
	public static boolean INTEGRATION_BIOMESOPLENTY = true;
	public static boolean INTEGRATION_NATURA = true;
	public static boolean STORAGE_BIOMESOPLENTY = true;
	public static boolean STORAGE_NATURA = true;
	public static boolean INTEGRATION_FORESTRY = true;
	public static boolean INTEGRATION_IMMERSIVEENGINEERING = true;

	public static void init(FMLPreInitializationEvent event) {
		Configuration config = new Configuration(event.getSuggestedConfigurationFile());
		config.load();

		INTEGRATION_BIOMESOPLENTY = config.getBoolean("INTEGRATION_BIOMESOPLENTY", "integration", INTEGRATION_BIOMESOPLENTY, "If true, then furniture for BiomesOPlenty will be generated");
		INTEGRATION_NATURA = config.getBoolean("INTEGRATION_NATURA", "integration", INTEGRATION_NATURA, "If true, then furniture for Natura will be generated");
		STORAGE_BIOMESOPLENTY = config.getBoolean("STORAGE_BIOMESOPLENTY", "integration", true,
				"Add dining chairs, tables, shelves and storage in Biomes O' Plenty woods (up to 256 block IDs). Decide before upgrading a world.");
		STORAGE_NATURA = config.getBoolean("STORAGE_NATURA", "integration", true,
				"Add dining chairs, tables, shelves and storage in Natura woods (up to 208 block IDs). Decide before upgrading a world.");
		INTEGRATION_FORESTRY = config.getBoolean("INTEGRATION_FORESTRY", "integration", INTEGRATION_FORESTRY, "If true, then furniture for Forestry will be generated");
		INTEGRATION_IMMERSIVEENGINEERING = config.getBoolean("INTEGRATION_IMMERSIVEENGINEERING", "integration", INTEGRATION_IMMERSIVEENGINEERING, "If true, then furniture for Immersive Engineerig will be generated");
		INTEGRATION_BASEMETALS = config.getBoolean("INTEGRATION_BASEMETALS", "integration", INTEGRATION_BASEMETALS, "Enable Base Metals sconce materials when available");
		INTEGRATION_MINERALOGY = config.getBoolean("INTEGRATION_MINERALOGY", "integration", INTEGRATION_MINERALOGY, "Enable rock salt lighting when Mineralogy is available");

		GENERATE_SHIELD_CHAIRS = config.getBoolean("GENERATE_SHIELD_CHAIRS", "options", GENERATE_SHIELD_CHAIRS, "If true, then shield chairs will be generated");
		GENERATE_CLASSIC_CHAIRS = config.getBoolean("GENERATE_CLASSIC_CHAIRS", "options", GENERATE_CLASSIC_CHAIRS, "If true, then classic chairs will be generated");
		GENERATE_DINING_CHAIRS = config.getBoolean("GENERATE_DINING_CHAIRS", "options", true, "Generate dining chairs for enabled woods");
		GENERATE_WINGBACK_CHAIRS = config.getBoolean("GENERATE_WINGBACK_CHAIRS", "options", GENERATE_WINGBACK_CHAIRS, "Generate multiblock wingback chairs when classic chairs are enabled");
		GENERATE_THRONES = config.getBoolean("GENERATE_THRONES", "options", GENERATE_THRONES, "Generate multiblock throne chairs");
		GENERATE_CANOPY_BEDS = config.getBoolean("GENERATE_CANOPY_BEDS", "options", GENERATE_CANOPY_BEDS, "Generate canopy beds");
		GENERATE_WOOD_BEDS = config.getBoolean("GENERATE_WOOD_BEDS", "options", GENERATE_WOOD_BEDS, "Generate wooden beds");

		GENERATE_SHORT_STOOLS = config.getBoolean("GENERATE_SHORT_STOOLS", "options", GENERATE_SHORT_STOOLS, "If true, then short stools will be generated");
		GENERATE_TALL_STOOLS = config.getBoolean("GENERATE_TALL_STOOLS", "options", GENERATE_TALL_STOOLS, "If true, then tall stools will be generated");
		GENERATE_WOOD_BENCHES = config.getBoolean("GENERATE_WOOD_BENCHES", "options", GENERATE_WOOD_BENCHES, "If true, then wooden benches will be generated");
		GENERATE_LIGHTS = config.getBoolean("GENERATE_LIGHTS", "options", GENERATE_LIGHTS, "If true, then lighting blocks and items will be generated");
		GENERATE_SCONCES = config.getBoolean("GENERATE_SCONCES", "options", GENERATE_SCONCES, "If true, then iron sconces will be generated");
		GENERATE_GLOW_LAMPS = config.getBoolean("GENERATE_GLOW_LAMPS", "options", GENERATE_GLOW_LAMPS, "If true, then glow lamps will be generated");
		GENERATE_LAVA_LAMPS = config.getBoolean("GENERATE_LAVA_LAMPS", "options", GENERATE_LAVA_LAMPS, "If true, then lava lamps will be generated");
		GENERATE_REDSTONE_LAMPS = config.getBoolean("GENERATE_REDSTONE_LAMPS", "options", GENERATE_REDSTONE_LAMPS, "If true, then redstone lamps will be generated");
		GENERATE_CANDLES = config.getBoolean("GENERATE_CANDLES", "options", GENERATE_CANDLES, "Generate standalone candles and sconce candle variants");

		CFM_CONVERSION_RECIPES = config.getBoolean("CFM_CONVERSION_RECIPES", "options", CFM_CONVERSION_RECIPES, "If true, recipes for converting chairs from Crayfish Furniture Mod will be added");
		FORCE_CFM_CHAIR_CONVERSION = config.getBoolean("FORCE_CFM_CHAIR_CONVERSION", "options", false, "Convert CFM wooden chairs to classic chairs even while CFM is installed");
		FORCE_CFM_FURNITURE_CONVERSION = config.getBoolean("FORCE_CFM_FURNITURE_CONVERSION", "options", false,
			"Convert supported CFM furniture and candles when loading chunks even while CFM is installed");
		VANILLA_FOOD_SURFACES = config.getBoolean("VANILLA_FOOD_SURFACES", "options", true,
			"Sneak-right-click a full-height vanilla surface with a known vanilla food to display one portion; ordinary item use and IAF furniture are unchanged");
		GENERATE_DINING_TABLES = config.getBoolean("GENERATE_DINING_TABLES", "options", true, "Generate dining tables for enabled woods");
		GENERATE_LOW_TABLES = config.getBoolean("GENERATE_LOW_TABLES", "options", true, "Generate low tables for enabled woods");
		GENERATE_WALL_SHELVES = config.getBoolean("GENERATE_WALL_SHELVES", "options", true, "Generate wall shelves for enabled woods");
		GENERATE_CABINETS = config.getBoolean("GENERATE_CABINETS", "options", true, "Generate cabinets for enabled woods");
		GENERATE_HALF_CABINETS = config.getBoolean("GENERATE_HALF_CABINETS", "options", true, "Generate half-depth cabinets for enabled woods");
		GENERATE_BEDSIDE_CABINETS = config.getBoolean("GENERATE_BEDSIDE_CABINETS", "options", true, "Generate bedside cabinets for enabled woods");
		GENERATE_DRAWER_UNITS = config.getBoolean("GENERATE_DRAWER_UNITS", "options", true, "Generate full- and half-depth drawer units for enabled woods");
		GENERATE_STORAGE_BENCHES = config.getBoolean("GENERATE_STORAGE_BENCHES", "options", true, "Generate storage benches for enabled wooden benches");
		GENERATE_TOOL_RACKS = config.getBoolean("GENERATE_TOOL_RACKS", "options", true, "Generate wall tool racks for enabled woods");
		GENERATE_CRATES = config.getBoolean("GENERATE_CRATES", "options", true, "Generate shipping crates for enabled woods");
		GENERATE_BARRELS = config.getBoolean("GENERATE_BARRELS", "options", true, "Generate ordinary 16000 mB fluid barrels");
		GENERATE_SIDE_BARRELS = config.getBoolean("GENERATE_SIDE_BARRELS", "options", true, "Generate side barrels and their conversion recipes");
		GENERATE_BOTTLE_RACKS = config.getBoolean("GENERATE_BOTTLE_RACKS", "options", true, "Generate wall and freestanding bottle racks");
		GENERATE_SHELVING_UNITS = config.getBoolean("GENERATE_SHELVING_UNITS", "options", true, "Generate wall-mounted and freestanding shelving units");
		GENERATE_GLASS_VASES = config.getBoolean("GENERATE_GLASS_VASES", "options", true, "Generate the sixteen coloured glass vases");
		config.save();
	}
}
