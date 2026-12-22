package zone.moddev.mc.ironagefurniture.init;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import org.junit.After;
import org.junit.Test;

import zone.moddev.mc.ironagefurniture.IronAgeFurnitureConfiguration;

public class WoodStorageTest {

	private static final Predicate<String> BOTH_MODS = Arrays.asList("BiomesOPlenty", "natura")::contains;
	private final boolean bop = IronAgeFurnitureConfiguration.INTEGRATION_BIOMESOPLENTY;
	private final boolean natura = IronAgeFurnitureConfiguration.INTEGRATION_NATURA;
	private final boolean bopStorage = IronAgeFurnitureConfiguration.STORAGE_BIOMESOPLENTY;
	private final boolean naturaStorage = IronAgeFurnitureConfiguration.STORAGE_NATURA;

	@After
	public void restoreSettings() {
		IronAgeFurnitureConfiguration.INTEGRATION_BIOMESOPLENTY = bop;
		IronAgeFurnitureConfiguration.INTEGRATION_NATURA = natura;
		IronAgeFurnitureConfiguration.STORAGE_BIOMESOPLENTY = bopStorage;
		IronAgeFurnitureConfiguration.STORAGE_NATURA = naturaStorage;
	}

	@Test
	public void storageSettingsLeaveExistingWoodsAvailable() {
		IronAgeFurnitureConfiguration.INTEGRATION_BIOMESOPLENTY = true;
		IronAgeFurnitureConfiguration.INTEGRATION_NATURA = true;
		List<String> existing = WoodVariantHelper.woodSuffixes(false, BOTH_MODS);
		assertEquals(35, existing.size());
		assertTrue(existing.contains("biomesoplenty_jacaranda"));
		assertTrue(existing.contains("biomesoplenty_umbran"));
		assertTrue(existing.contains("natura_willow"));

		checkStorage(true, true, 35, existing);
		checkStorage(false, true, 19, existing);
		checkStorage(true, false, 22, existing);
		checkStorage(false, false, 6, existing);
	}

	private void checkStorage(boolean includeBop, boolean includeNatura, int count, List<String> existing) {
		IronAgeFurnitureConfiguration.STORAGE_BIOMESOPLENTY = includeBop;
		IronAgeFurnitureConfiguration.STORAGE_NATURA = includeNatura;
		assertEquals(existing, WoodVariantHelper.woodSuffixes(false, BOTH_MODS));
		List<String> storage = WoodVariantHelper.woodSuffixes(true, BOTH_MODS);
		assertEquals(count, storage.size());
		for (String wood : existing) {
			boolean expected = (!wood.startsWith("biomesoplenty_") || includeBop)
					&& (!wood.startsWith("natura_") || includeNatura);
			assertEquals(wood, expected, storage.contains(wood));
		}
	}

	@Test
	public void storageCannotEnableAnAbsentOrDisabledIntegration() {
		IronAgeFurnitureConfiguration.STORAGE_BIOMESOPLENTY = true;
		IronAgeFurnitureConfiguration.STORAGE_NATURA = true;
		IronAgeFurnitureConfiguration.INTEGRATION_BIOMESOPLENTY = false;
		IronAgeFurnitureConfiguration.INTEGRATION_NATURA = false;
		List<String> vanilla = WoodVariantHelper.woodSuffixes(true, BOTH_MODS);
		assertEquals(6, vanilla.size());
		assertTrue(vanilla.contains("big_oak"));
		IronAgeFurnitureConfiguration.INTEGRATION_BIOMESOPLENTY = true;
		IronAgeFurnitureConfiguration.INTEGRATION_NATURA = true;
		assertEquals(vanilla, WoodVariantHelper.woodSuffixes(true, mod -> false));
		assertFalse(WoodVariantHelper.woodSuffixes(true, "natura"::equals).contains("biomesoplenty_fir"));
	}
}
