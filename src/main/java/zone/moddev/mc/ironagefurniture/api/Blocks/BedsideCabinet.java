package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityBedsideCabinet;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.StorageBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.PanelledFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageDefinition;
import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** The upper and lower drawers have separate inventories; the top remains available for surface items. */
public class BedsideCabinet extends StorageBlock {

	/** The asset generator reads this nested class without constructing or registering a Minecraft block. */
	public static final class Design {
		public static final StorageDefinition STORAGE = StorageDefinition.builder()
			.appearance(FurnitureAppearance.builder()
				.woodTexture("#planks")
				.feetTexture("#log")
				.handleTexture("#log")
				.build())
			.frame(PanelledFrameDefinition.builder()
				.bodyWidthPixels(12)
				.heightPixels(12)
				.topThicknessPixels(1.5)
				.topOverhangPixels(1)
				.cornerFeetPixels(2)
				.build())
			.topSurface("top")
			.drawerTopClearancePixels(0.625)
			.drawerDepthPixels(7)
			.drawerHandleDepthPixels(0.5)
			.drawerTravelPixels(1.5)
			.drawer(DrawerDefinition.builder("upper")
				.titleKey("container.ironagefurniture.upper_drawer")
				.inventoryRows(1)
				.build())
			.drawer(DrawerDefinition.builder("lower")
				.titleKey("container.ironagefurniture.lower_drawer")
				.inventoryRows(1)
				.build())
			.build();

		private Design() { }
	}

	public static final StorageDefinition DEFINITION = Design.STORAGE;
	public static final SurfaceDefinition TOP = DEFINITION.getSurface();
	public static final double TOP_HEIGHT = TOP.getHeight();

	public BedsideCabinet(Material material, float resistance, float hardness) {
		super(material, resistance, hardness);

		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
		this.setSoundType(SoundType.WOOD);
		this.setHarvestLevel("axe", 0);
	}

	@Override
	protected StorageDefinition getStorageDefinition() {
		return DEFINITION;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityBedsideCabinet();
	}
}
