package com.herblorerecipes;

import java.io.IOException;
import java.lang.reflect.Method;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

/**
 * Snapshot of every tooltip the plugin can show, under a few configs. Item names are numeric ids ("#249").
 */
public class TooltipGoldenTest
{

	@Test
	public void testConfigMatchesRealDefaults() throws ReflectiveOperationException
	{
		HerbloreRecipesConfig realDefaults = new HerbloreRecipesConfig()
		{
		};
		TestConfig testDefaults = new TestConfig();
		for (Method method : HerbloreRecipesConfig.class.getMethods())
		{
			if (method.getParameterCount() == 0)
			{
				assertEquals(method.getName(), method.invoke(realDefaults), method.invoke(testDefaults));
			}
		}
	}

	@Test
	public void defaultConfig() throws IOException
	{
		GoldenFile.check("default", TooltipHarness.dump(new TestConfig()));
	}

	@Test
	public void allEnabled() throws IOException
	{
		GoldenFile.check("all-enabled", TooltipHarness.dump(TestConfig.allEnabled()));
	}

	@Test
	public void noIngredientsOrLevels() throws IOException
	{
		TestConfig config = new TestConfig();
		config.level = false;
		config.primaryIngredients = false;
		config.secondaryIngredients = false;
		GoldenFile.check("no-ingredients", TooltipHarness.dump(config));
	}

	@Test
	public void impRepellentIngredientsShown() throws IOException
	{
		TestConfig config = new TestConfig();
		config.impRepellentIngredients = true;
		GoldenFile.check("imp-repellent-ingredients", TooltipHarness.dump(config));
	}

	@Test
	public void ingredientTooltipsOff() throws IOException
	{
		TestConfig config = new TestConfig();
		config.potions = false;
		config.primaries = false;
		config.secondaries = false;
		config.complex = false;
		GoldenFile.check("ingredient-tooltips-off", TooltipHarness.dump(config));
	}

	@Test
	public void ingredientFormsOff() throws IOException
	{
		TestConfig config = new TestConfig();
		config.grimy = false;
		config.seeds = false;
		config.unfinished = false;
		GoldenFile.check("ingredient-forms-off", TooltipHarness.dump(config));
	}
}
