package zone.moddev.mc.ironagefurniture.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import zone.moddev.mc.ironagefurniture.api.Blocks.SingleWoodBed;
import zone.moddev.mc.ironagefurniture.api.Blocks.DoubleWoodBed;
import zone.moddev.mc.skysfurniturecore.api.bedding.MultipartBedBlock;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityUpholstery;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourProperty;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Bootstrap;
import net.minecraftforge.common.property.IExtendedBlockState;

public class BedUpholsteryTest {
	@BeforeClass public static void bootstrap() { Bootstrap.register(); }

	@Test public void plainBedsHaveColourStorageWithoutChangingTheirSavedMetadata() {
		for (boolean doubleBed : new boolean[] { false, true }) {
			MultipartBedBlock bed = doubleBed ? new DoubleWoodBed(Material.WOOD, 10, 3) : new SingleWoodBed(Material.WOOD, 10, 3);
			for (int metadata = 0; metadata < (doubleBed ? 16 : 8); metadata++) {
				IBlockState state = bed.getStateFromMeta(metadata);
				assertEquals(metadata, bed.getMetaFromState(state));
				assertTrue(bed.hasTileEntity(state));
				assertTrue(bed.createTileEntity(null, state) instanceof TileEntityUpholstery);
				assertTrue(((IExtendedBlockState)state).getUnlistedNames()
						.contains(UpholsteryColourProperty.COLOUR));
			}
		}
	}
}
