package com.synergy.machines.compat.jei;

import static com.synergy.machines.Main.MODULE_ID;

import java.util.List;
import com.devdyna.cakesticklib.api.primitive.BigMap;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.*;
import com.synergy.machines.compat.jei.categories.*;
import com.synergy.machines.init.Material;
import com.synergy.machines.init.builders.alloy_smelter.AlloySmelterScreen;
import com.synergy.machines.init.builders.caster.CasterScreen;
import com.synergy.machines.init.builders.compressor.CompressorScreen;
import com.synergy.machines.init.builders.extractor.ExtractorScreen;
import com.synergy.machines.init.builders.framework.FrameworkScreen;
import com.synergy.machines.init.builders.furnace.ElectricFurnaceScreen;
import com.synergy.machines.init.builders.macerator.MaceratorScreen;
import com.synergy.machines.init.builders.melter.MelterScreen;
import com.synergy.machines.init.builders.rock_crusher.RockCrusherScreen;
import com.synergy.machines.init.types.zMachines;
import com.synergy.machines.init.types.zRecipeTypes;

import mezz.jei.api.*;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.*;

@JeiPlugin
public class PluginJEI implements IModPlugin {

        @Override
        public Identifier getPluginUid() {
                return x.rl(MODULE_ID, "jei_plugin");
        }

        @Override
        public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
                r.addCraftingStation(AlloySmelterCategory.TYPE, x.item(zMachines.ALLOY_SMELTER.item().get()));
                r.addCraftingStation(CasterCategory.TYPE, x.item(zMachines.CASTING_FACTORY.item().get()));
                r.addCraftingStation(CompressorCategory.TYPE, x.item(zMachines.COMPRESSOR.item().get()));
                r.addCraftingStation(ElectricFurnaceCategory.TYPE, x.item(zMachines.ELECTRIC_FURNACE.item().get()));
                r.addCraftingStation(ExtractorCategory.TYPE, x.item(zMachines.EXTRACTOR.item().get()));
                r.addCraftingStation(MaceratorCategory.TYPE, x.item(zMachines.MACERATOR.item().get()));
                r.addCraftingStation(MelterCategory.TYPE, x.item(zMachines.ELECTRIC_MELTER.item().get()));
                r.addCraftingStation(RockCrusherCategory.TYPE, x.item(zMachines.ROCK_CRUSHER.item().get()));
                r.addCraftingStation(FrameworkStepCategory.TYPE, x.item(zMachines.FRAMEWORK.item().get()));
                r.addCraftingStation(FrameworkGenCategory.TYPE, x.item(zMachines.FRAMEWORK.item().get()));
        }

        @Override
        public void registerCategories(IRecipeCategoryRegistration r) {
                var helper = r.getJeiHelpers().getGuiHelper();

                r.addRecipeCategories(
                                new AlloySmelterCategory(helper),
                                new CasterCategory(helper),
                                new CompressorCategory(helper),
                                new ElectricFurnaceCategory(helper),
                                new ExtractorCategory(helper),
                                new MaceratorCategory(helper),
                                new MelterCategory(helper),
                                new RockCrusherCategory(helper),
                                new FrameworkStepCategory(helper),
                                new FrameworkGenCategory(helper));
        }

        @Override
        public void registerRecipes(IRecipeRegistration r) {
                r.addRecipes(AlloySmelterCategory.TYPE,
                                getRecipes(zMachines.ALLOY_SMELTER.recipe().getType()));

                r.addRecipes(CasterCategory.TYPE,
                                getRecipes(zMachines.CASTING_FACTORY.recipe().getType()));

                r.addRecipes(CompressorCategory.TYPE,
                                getRecipes(zMachines.COMPRESSOR.recipe().getType()));

                r.addRecipes(ElectricFurnaceCategory.TYPE,
                                getRecipes(zMachines.ELECTRIC_FURNACE.recipe().getType()));

                if (!Config.ElectricFurnace.DISABLE_VANILLA.get())
                        r.addRecipes(ElectricFurnaceCategory.TYPE,
                                        ElectricFurnaceCategory.fromSmelting(getRecipes(RecipeType.SMELTING)));

                if (!Config.Framework.DISABLE_VANILLA.get())
                        r.addRecipes(FrameworkStepCategory.TYPE,
                                        FrameworkStepCategory.fromSmelting(getRecipes(RecipeType.SMELTING)));

                r.addRecipes(ExtractorCategory.TYPE,
                                getRecipes(zMachines.EXTRACTOR.recipe().getType()));

                r.addRecipes(MaceratorCategory.TYPE,
                                getRecipes(zMachines.MACERATOR.recipe().getType()));

                r.addRecipes(MelterCategory.TYPE,
                                getRecipes(zMachines.ELECTRIC_MELTER.recipe().getType()));

                r.addRecipes(RockCrusherCategory.TYPE,
                                getRecipes(zMachines.ROCK_CRUSHER.recipe().getType()));

                r.addRecipes(FrameworkStepCategory.TYPE,
                                getRecipes(zMachines.FRAMEWORK.recipe().getType()));

                r.addRecipes(FrameworkGenCategory.TYPE,
                                getRecipes(zRecipeTypes.FRAMEWORK_GENERATOR.getType()));

        }

        @Override
        public void registerGuiHandlers(IGuiHandlerRegistration r) {

                BigMap.<Class<? extends AbstractContainerScreen<?>>, IRecipeType<RecipeHolder<?>>>of(
                                MaceratorScreen.class, MaceratorCategory.TYPE,
                                CompressorScreen.class, CompressorCategory.TYPE,
                                AlloySmelterScreen.class, AlloySmelterCategory.TYPE,
                                ElectricFurnaceScreen.class, ElectricFurnaceCategory.TYPE,
                                ExtractorScreen.class, ExtractorCategory.TYPE,
                                CasterScreen.class, CasterCategory.TYPE,
                                MelterScreen.class, MelterCategory.TYPE,
                                RockCrusherScreen.class, RockCrusherCategory.TYPE,
                                FrameworkScreen.class, FrameworkStepCategory.TYPE)
                                .forEach((c, t) -> r.addRecipeClickArea(c, 176, 110, 20, 18, t));

                r.addRecipeClickArea(FrameworkScreen.class, -20, 83 + 5, 20, 18, FrameworkGenCategory.TYPE);

        }

        @Override
        public void registerIngredientAliases(IIngredientAliasRegistration r) {
                Material.getAllAddons().forEach(i -> r.addAlias(i, MODULE_ID + ".jei.alias.addon.framework"));

        }

        private <C extends RecipeInput, T extends Recipe<C>> List<RecipeHolder<T>> getRecipes(RecipeType<T> type) {
                return List.copyOf(Client.getRecipeCollector().byType(type));
        }

}
