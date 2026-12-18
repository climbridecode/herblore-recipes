package com.herblorerecipes.tooltip;

import com.herblorerecipes.TestConfig;
import net.runelite.api.gameval.ItemID;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class TooltipRendererTest
{

	private static final RecipeIndex INDEX = RecipeIndex.build();

	private static String name(int itemId)
	{
		return "#" + itemId;
	}

	/** Renders with the given config and returns the text without colour tags, one line per line break. */
	private static String plain(int itemId, TestConfig config)
	{
		return new TooltipRenderer(INDEX, TooltipRendererTest::name, config).render(itemId)
			.map(text -> text.replace("</br>", "\n").replaceAll("<[^>]*>", ""))
			.orElse(null);
	}

	private static String plain(int itemId)
	{
		return plain(itemId, new TestConfig());
	}

	@Test
	public void defaultConfigShowsCompactIngredientTooltipsAndSkipsPotionsAndPastes()
	{
		assertEquals(
			"Primary for:\n" +
				"lvl 55: Super strength (1st: #" + ItemID.KWUARM + " - 2nd: #" + ItemID.LIMPWURT_ROOT + ")\n" +
				"lvl 60: Weapon poison (1st: #" + ItemID.KWUARM + " - 2nd: #" + ItemID.DRAGON_SCALE_DUST + ")\n",
			plain(ItemID.KWUARM));
		assertEquals(
			"Clean for:\n" +
				"lvl 66: Super defence (1st: #" + ItemID.CADANTINE + " - 2nd: #" + ItemID.WHITE_BERRIES + ")\n" +
				"lvl 80: Bastion potion (1st: #" + ItemID.CADANTINE + " - 2nd: #" + ItemID.WINE_OF_ZAMORAK + ")\n" +
				"lvl 80: Battlemage potion (1st: #" + ItemID.CADANTINE + " - 2nd: #" + ItemID.CACTUS_POTATO + ")\n",
			plain(ItemID.UNIDENTIFIED_CADANTINE));
		assertEquals(null, plain(ItemID._4DOSE1ATTACK));
		assertEquals(null, plain(ItemID.MM_MOX_PASTE));
	}

	@Test
	public void cleanHerbShowsPasteThenPotions()
	{
		assertEquals(
			"Paste for:\n" +
				"lvl 1: Mox paste (1st: #249)\n" +
				"Primary for:\n" +
				"lvl 3: Attack potion (1st: #249 - 2nd: #221)\n" +
				"lvl 19: Guam tar (1st: #249 - 2nd: #1939)\n" +
				"Secondary for:\n" +
				"lvl 18: Guthix rest tea [#" + ItemID.CUP_HOT_WATER + "] (1st: #255 - 2nd: #249, #251)\n",
			plain(ItemID.GUAM_LEAF, TestConfig.allEnabled()));
	}

	@Test
	public void grimyHerbShowsPasteUnderItsOwnLabel()
	{
		assertEquals(
			"Paste for:\n" +
				"lvl 1: Mox paste (1st: #249)\n" +
				"Secondary for:\n" +
				"lvl 18: Guthix rest tea [#" + ItemID.CUP_HOT_WATER + "] (1st: #255 - 2nd: #249, #251)\n" +
				"Clean for:\n" +
				"lvl 3: Attack potion (1st: #249 - 2nd: #221)\n" +
				"lvl 19: Guam tar (1st: #249 - 2nd: #1939)\n",
			plain(ItemID.UNIDENTIFIED_GUAM, TestConfig.allEnabled()));
	}

	@Test
	public void seedShowsPaste()
	{
		assertEquals(
			"Paste for:\n" +
				"lvl 1: Mox paste (1st: #249)\n" +
				"Seed for:\n" +
				"lvl 3: Attack potion (1st: #249 - 2nd: #221)\n",
			plain(ItemID.GUAM_SEED, TestConfig.allEnabled()));
	}

	@Test
	public void pasteItemListsTheHerbsThatMakeIt()
	{
		TestConfig config = new TestConfig();
		config.pastes = true;

		assertEquals(
			"To make Mox paste:\n" +
				"lvl 1: #249\n" +
				"lvl 1: #" + ItemID.MARENTILL + "\n" +
				"lvl 1: #" + ItemID.TARROMIN + "\n" +
				"lvl 1: #" + ItemID.HARRALANDER + "\n",
			plain(ItemID.MM_MOX_PASTE, config));
	}

	@Test
	public void pasteItemKeepsTheHigherLevelHerbsDistinguishable()
	{
		TestConfig config = new TestConfig();
		config.pastes = true;
		String aga = plain(ItemID.MM_AGA_PASTE, config);

		assertTrue(aga, aga.contains("lvl 60: #" + ItemID.HUASCA + "\n"));
		assertTrue(aga, aga.contains("lvl 60: #" + ItemID.DWARF_WEED + "\n"));
		assertTrue(aga, aga.contains("lvl 1: #" + ItemID.IRIT_LEAF + "\n"));
	}

	@Test
	public void pasteItemHerbsFollowTheLevelToggleButNotTheIngredientToggles()
	{
		TestConfig config = new TestConfig();
		config.pastes = true;
		config.level = false;
		config.primaryIngredients = false;
		config.secondaryIngredients = false;

		assertEquals(
			"To make Mox paste:\n" +
				"#249\n" +
				"#" + ItemID.MARENTILL + "\n" +
				"#" + ItemID.TARROMIN + "\n" +
				"#" + ItemID.HARRALANDER + "\n",
			plain(ItemID.MM_MOX_PASTE, config));
	}

	@Test
	public void potionShowsItsRequirementsThenWhatItIsABaseFor()
	{
		assertEquals(
			"Requirements for Attack potion:\n" +
				"lvl 3: Attack potion (1st: #249 - 2nd: #221)\n" +
				"Base for:\n" +
				"lvl 4: Attack mix [Attack potion] (2nd: #11324)\n",
			plain(ItemID._4DOSE1ATTACK, TestConfig.allEnabled()));
	}

	@Test
	public void unknownItemHasNoTooltip()
	{
		assertEquals(null, plain(ItemID.COINS));
	}

	@Test
	public void seedToggleHidesTheSeedAndItsPasteButNotOtherForms()
	{
		TestConfig config = TestConfig.allEnabled();
		config.seeds = false;

		assertEquals(null, plain(ItemID.GUAM_SEED, config));
		assertTrue(plain(ItemID.GUAM_LEAF, config).contains("Paste for:"));
		assertTrue(plain(ItemID.UNIDENTIFIED_GUAM, config).contains("Clean for:"));
	}

	@Test
	public void grimyToggleHidesOnlyTheGrimySections()
	{
		TestConfig config = new TestConfig();
		config.grimy = false;

		assertEquals(
			"Secondary for:\n" +
				"lvl 18: Guthix rest tea (1st: #255 - 2nd: #249, #251)\n",
			plain(ItemID.UNIDENTIFIED_GUAM, config));
	}

	@Test
	public void primaryToggleHidesPasteOnCleanHerbs()
	{
		TestConfig config = TestConfig.allEnabled();
		config.primaries = false;

		assertFalse(plain(ItemID.GUAM_LEAF, config).contains("Paste for:"));
		assertFalse(plain(ItemID.GUAM_LEAF, config).contains("Primary for:"));
	}

	@Test
	public void potionToggleHidesPotionTooltips()
	{
		TestConfig config = TestConfig.allEnabled();
		config.potions = false;

		assertFalse(plain(ItemID._4DOSE1ATTACK, config).contains("Requirements for"));
	}

	@Test
	public void pasteToggleHidesThePasteItemTooltipButNotPotions()
	{
		TestConfig config = TestConfig.allEnabled();
		config.pastes = false;

		assertEquals(null, plain(ItemID.MM_MOX_PASTE, config));
		assertTrue(plain(ItemID._4DOSE1ATTACK, config).contains("Requirements for"));
	}

	@Test
	public void pasteItemTooltipDoesNotNeedThePotionToggle()
	{
		TestConfig config = new TestConfig();
		config.pastes = true;
		config.potions = false;

		assertTrue(plain(ItemID.MM_MOX_PASTE, config).startsWith("To make Mox paste:"));
	}

	@Test
	public void herbPasteToggleHidesPasteOnCleanGrimyAndSeedButKeepsTheirOtherSections()
	{
		TestConfig config = TestConfig.allEnabled();
		config.pastesOnHerbs = false;

		String clean = plain(ItemID.GUAM_LEAF, config);
		assertFalse(clean, clean.contains("Paste for:"));
		assertTrue(clean, clean.contains("Primary for:"));

		String grimy = plain(ItemID.UNIDENTIFIED_GUAM, config);
		assertFalse(grimy, grimy.contains("Paste for:"));
		assertTrue(grimy, grimy.contains("Clean for:"));

		assertEquals(
			"Seed for:\n" +
				"lvl 3: Attack potion (1st: #249 - 2nd: #221)\n",
			plain(ItemID.GUAM_SEED, config));
	}

	@Test
	public void herbPasteToggleDoesNotAffectThePasteItemTooltip()
	{
		TestConfig config = TestConfig.allEnabled();
		config.pastesOnHerbs = false;

		assertTrue(plain(ItemID.MM_MOX_PASTE, config).startsWith("To make Mox paste:"));
	}

	@Test
	public void herbPasteAlsoNeedsTheHerbFormsOwnToggle()
	{
		TestConfig config = TestConfig.allEnabled();
		config.primaries = false;

		assertFalse(plain(ItemID.GUAM_LEAF, config).contains("Paste for:"));
		assertTrue(plain(ItemID.UNIDENTIFIED_GUAM, config).contains("Paste for:"));
	}

	@Test
	public void contentTogglesTrimTheLines()
	{
		TestConfig config = TestConfig.allEnabled();
		config.level = false;
		config.primaryIngredients = false;
		assertEquals(
			"Requirements for Attack potion:\n" +
				"Attack potion (2nd: #221)\n" +
				"Base for:\n" +
				"Attack mix [Attack potion] (2nd: #11324)\n",
			plain(ItemID._4DOSE1ATTACK, config));

		config.secondaryIngredients = false;
		assertEquals(
			"Requirements for Attack potion:\n" +
				"Attack potion\n" +
				"Base for:\n" +
				"Attack mix [Attack potion]\n",
			plain(ItemID._4DOSE1ATTACK, config));
	}

	@Test
	public void impRepellentFlowersAreSummarisedUnlessAsked()
	{
		assertEquals(
			"Primary for:\n" +
				"lvl 3: Imp repellent (2nd: Various flowers...)\n",
			plain(ItemID.MARIGOLD));

		TestConfig config = new TestConfig();
		config.impRepellentIngredients = true;
		String detailed = plain(ItemID.MARIGOLD, config);
		assertTrue(detailed, detailed.contains("2nd: #" + ItemID.MARIGOLD));
		assertFalse(detailed, detailed.contains("Various flowers"));
	}

	@Test
	public void potionWithABaseThatIsNotWaterIsTaggedWithIt()
	{
		TestConfig config = new TestConfig();
		config.potionBase = true;
		String cadantine = plain(ItemID.CADANTINE, config);

		assertTrue(cadantine, cadantine.contains("lvl 80: Bastion potion [#" + ItemID.VIAL_BLOOD + "] (1st: #"
			+ ItemID.CADANTINE + " - 2nd: #" + ItemID.WINE_OF_ZAMORAK + ")\n"));
		assertFalse(cadantine, cadantine.contains("Super defence ["));

		String irit = plain(ItemID.IRIT_LEAF, config);
		assertTrue(irit, irit.contains("Antidote++ [#" + ItemID.VIAL_COCONUT_MILK + "]"));
		assertFalse(irit, irit.contains("Superantipoison ["));
	}

	@Test
	public void potionTooltipTagsItsOwnBase()
	{
		TestConfig config = new TestConfig();
		config.potions = true;
		config.potionBase = true;
		String bastion = plain(ItemID._4DOSEBASTION, config);

		assertTrue(bastion, bastion.contains("lvl 80: Bastion potion [#" + ItemID.VIAL_BLOOD + "]"));
	}

	@Test
	public void baseTagCanBeSwitchedOff()
	{
		String cadantine = plain(ItemID.CADANTINE);

		assertTrue(cadantine, cadantine.contains("lvl 80: Bastion potion (1st: #"));
		assertFalse(cadantine, cadantine.contains("["));

		String amylase = plain(ItemID.AMYLASE);
		assertTrue(amylase, amylase.contains("lvl 77: Stamina potion (1st: #" + ItemID.AMYLASE + ")\n"));
		assertFalse(amylase, amylase.contains("["));
	}

	@Test
	public void complexPotionShowsItsBasePotion()
	{
		TestConfig config = TestConfig.allEnabled();

		assertEquals(
			"Primary for:\n" +
				"lvl 77: Stamina potion [Super energy] (1st: #" + ItemID.AMYLASE + ")\n",
			plain(ItemID.AMYLASE, config));

		assertEquals(
			"Primary for:\n" +
				"lvl 84: Extended antifire [Antifire potion] (1st: #" + ItemID.LAVA_SHARD + ")\n" +
				"lvl 98: Extended super antifire [Super antifire potion] (1st: #" + ItemID.LAVA_SHARD + ")\n",
			plain(ItemID.LAVA_SHARD, config));

		String superCombat = plain(ItemID._4DOSE2COMBAT, config);
		assertTrue(superCombat, superCombat.contains(
			"lvl 90: Super combat potion [Super attack, Super strength, Super defence] (1st: #" + ItemID.TORSTOL + ")\n"));
	}

	@Test
	public void crystalDustShowsDivinePotionRecipesWithBases()
	{
		TestConfig config = new TestConfig();
		config.potionBase = true;
		String dust = plain(ItemID.PRIF_CRYSTAL_SHARD_CRUSHED, config);
		String shard = plain(ItemID.PRIF_CRYSTAL_SHARD, config);

		assertEquals(shard, dust);
		assertTrue(dust, dust.contains(
			"lvl 70: Divine super attack potion [Super attack] (1st: #" + ItemID.PRIF_CRYSTAL_SHARD_CRUSHED + ")\n"));
		assertTrue(dust, dust.contains(
			"lvl 97: Divine super combat potion [Super combat potion] (1st: #" + ItemID.PRIF_CRYSTAL_SHARD_CRUSHED + ")\n"));
	}

	@Test
	public void extendedSuperAntifireShowsBothRecipesAndDeduplicatesIdenticalLines()
	{
		assertEquals(
			"Requirements for Extended super antifire:\n" +
				"lvl 98: Extended super antifire [Extended antifire] (1st: #" + ItemID.CRUSHED_DRAGON_BONES + ")\n" +
				"lvl 98: Extended super antifire [Super antifire potion] (1st: #" + ItemID.LAVA_SHARD + ")\n" +
				"Base for:\n" +
				"lvl 99: Extended super antifire mix [Extended super antifire] (2nd: #" + ItemID.BRUT_CAVIAR + ")\n",
			plain(ItemID._4DOSE4ANTIDRAGON, TestConfig.allEnabled()));

		TestConfig minimalPotion = new TestConfig();
		minimalPotion.potions = true;
		minimalPotion.primaryIngredients = false;
		assertEquals(
			"Requirements for Extended super antifire:\n" +
				"lvl 98: Extended super antifire\n",
			plain(ItemID._4DOSE4ANTIDRAGON, minimalPotion));
	}
}
