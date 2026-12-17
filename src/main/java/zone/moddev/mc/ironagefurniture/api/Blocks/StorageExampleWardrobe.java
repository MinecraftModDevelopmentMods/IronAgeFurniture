package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityStorageExample;
import zone.moddev.mc.ironagefurniture.init.StorageExampleInitialiser;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.GridStorageBlock;
import zone.moddev.mc.skysfurniturecore.api.block.StoragePartBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.PanelledFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageCellDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageLayoutDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Creative-only example of a three-column storage layout.
 * A double-door cupboard spans the left two columns, a shelved cupboard occupies the right, and six drawers fill the bottom two rows.
 */
public final class StorageExampleWardrobe extends GridStorageBlock {

	public static final class Design {
		public static final StorageLayoutDefinition LAYOUT = createLayout();

		private static StorageLayoutDefinition createLayout() {
			StorageLayoutDefinition.Builder layout = StorageLayoutDefinition.builder()
				.columns(3)
				.row("lower_drawers").heightBlocks(0.5)
				.row("upper_drawers").heightBlocks(0.5)
				.row("cupboards").heightBlocks(2)
				.frame(PanelledFrameDefinition.builder().topThicknessPixels(1.5).topOverhangPixels(0.5))
				.appearance(FurnitureAppearance.builder()
					.woodTexture("minecraft:blocks/planks_oak")
					.handleTexture("minecraft:blocks/iron_block")
					.build())
				.cell(StorageCellDefinition.cupboard("wide_cupboard")
					.titleKey("Wide wardrobe compartment")
					.row("cupboards").column(0).columnsWide(2)
					.chestCapacity(4).doubleDoors().build())
				.cell(StorageCellDefinition.cupboard("tall_cupboard")
					.titleKey("Tall wardrobe compartment")
					.row("cupboards").column(2)
					.chestCapacity(2).internalShelves(3).build());

			String[] positions = {"left", "middle", "right"};
			for (int column = 0; column < positions.length; column++) {
				layout.cell(StorageCellDefinition.drawer("lower_" + positions[column])
					.titleKey("Lower " + positions[column] + " drawer")
					.row("lower_drawers").column(column).inventoryRows(1).build());

				layout.cell(StorageCellDefinition.drawer("upper_" + positions[column])
					.titleKey("Upper " + positions[column] + " drawer")
					.row("upper_drawers").column(column).inventoryRows(1).build());
			}

			return layout.build();
		}

		private Design() { }
	}

	public StorageExampleWardrobe() {
		super(Material.WOOD, 10, 1.5F);
		this.setSoundType(SoundType.WOOD);
		this.setHarvestLevel("axe", 0);
	}

	@Override
	public StorageLayoutDefinition getLayoutDefinition() {
		return Design.LAYOUT;
	}

	@Override
	public StoragePartBlock getPartBlock() {
		return StorageExampleInitialiser.PART;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityStorageExample();
	}
}
