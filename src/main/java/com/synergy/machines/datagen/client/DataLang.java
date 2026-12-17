package com.synergy.machines.datagen.client;

import static com.synergy.machines.Main.MODULE_ID;

import com.devdyna.cakesticklib.api.datagen.LangGenerators;
import com.devdyna.cakesticklib.api.utils.TipColors;
import com.devdyna.cakesticklib.api.utils.x;
import com.synergy.machines.Config;
import com.synergy.machines.init.Material;
import com.synergy.machines.init.types.*;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class DataLang extends LanguageProvider implements LangGenerators {

        public DataLang(PackOutput o) {
                super(o, MODULE_ID, "en_us");
        }

        @Override
        protected void addTranslations() {

                zFluids.zFluidTypes.getEntries()
                                .forEach(f -> addFluid(f.get(), x.display(f).replace(" Type", "")));
                zItems.zBucketItems.getEntries().forEach(i -> addItem(i, x.display(i)));
                zItems.zItem.getEntries().forEach(i -> addItem(i, x.display(i)));
                zItems.zAddons.getEntries().forEach(i -> addItem(i, x.display(i)));
                zBlocks.zBlockFluids.getEntries().forEach(b -> addBlock(b, x.display(b)));

                Material.getAllMachineTypes().forEach(m -> {
                        addBlock(m.block(), x.display(m.block()));
                        add(MODULE_ID + ".jei." + m.id(), x.display(m.item()) + " Recipes");
                });

                add(MODULE_ID + ".jei." + zMachines.FRAMEWORK.id() + ".step",
                                x.display(zMachines.FRAMEWORK.item()) + " Process Recipes");
                add(MODULE_ID + ".jei." + zMachines.FRAMEWORK.id() + ".gen",
                                x.display(zMachines.FRAMEWORK.item()) + " Generator Recipes");

                addBlock(zBlocks.SOLAR_PANEL, "Solar Panel");
                addBlock(zBlocks.LUNAR_PANEL, "Lunar Panel");

                addBlock(zBlocks.MACHINE_FRAME, "Machine Frame");

                add(MODULE_ID + ".creative_tab." + MODULE_ID, "Synergy : Machines");

                // advancements
                // TODO framework

                advKey(zMachines.ALLOY_SMELTER.id(), "Mix stuff", "Craft an alloy smelter");
                advKey(zMachines.CASTING_FACTORY.id(), "Cool it down!",
                                "Craft a casting factory");
                advKey(zMachines.COMPRESSOR.id(), "Don't put your finger here!",
                                "Craft a compressor");
                advKey(zMachines.ELECTRIC_FURNACE.id(), "Not an Iron Furnace",
                                "Craft an electric furnace");
                advKey(zMachines.EXTRACTOR.id(), "Extract the essential",
                                "Craft an extractor");
                advKey(zMachines.MACERATOR.id(), "Crush into dusts",
                                "Craft a macerator to process items into dusts");
                advKey(zMachines.ELECTRIC_MELTER.id(), "High temperatures",
                                "Craft an electric melter");
                advKey(zMachines.ROCK_CRUSHER.id(), "Rock 'n' Roll", "Craft a rock crusher");
                
                advKey(zMachines.FRAMEWORK.id(), "Complexity framed", "Craft a framework");

                advKey("framework_addons", "Let's mod it , Again!", "Obtain some framework addons");

                advKey("solar_panel", "Eco Green Energy for you", "Craft a solar panel");
                advKey("lunar_panel", "Light up on night", "Craft a lunar panel");

                advKey("machine_frame", "The core of everything", "Obtain a machine frame");

                advKey("wrought_iron_ingot", "One shade of gray",
                                "Combine some carbon dust with an iron ingot");

                add(MODULE_ID + ".advancement.root." + MODULE_ID, "Industrial Machines");
                add(MODULE_ID + ".advancement.root." + MODULE_ID + ".desc",
                                "The world need something to be more nicer");

                // config

                // TODO rework some display names to be more shorts

                addConfigTitle("core", "Base Machine and Upgrades");

                addConfigKey(Config.MACHINE_MAX_FE, "Base max energy stored");
                addConfigKey(Config.MACHINE_MAX_SPEED_UPGRADES_TYPE,
                                "Max Speed Increaser Upgrade Types usable foreach machine");
                addConfigKey(Config.MACHINE_MAX_ENERGY_EFFICIENCY_UPGRADES_TYPE,
                                "Max Energy Efficiency Upgrade Types usable foreach machine");
                addConfigKey(Config.MACHINE_MAX_LUCK_UPGRADES_TYPE,
                                "Max Secondary Output Increaser Upgrade Types usable foreach machine");
                addConfigKey(Config.MACHINE_MAX_FLUID_UPGRADES_TYPE,
                                "Max Fluid Efficiency Upgrade Types usable foreach machine");
                addConfigKey(Config.MACHINE_MINIMAL_TICK_DELAY, "Minimal tick delay based on upgrade installed");
                addConfigKey(Config.MACHINE_MINIMAL_FE_COST, "Minimal Energy cost based on upgrade installed");
                addConfigKey(Config.MACHINE_MINIMAL_FLUID_COST, "Minimal Fluid cost based on upgrade installed");
                addConfigKey(Config.MACHINE_MAXIMAL_LUCK, "Maximal Secondary Chance based on upgrade installed");

                addConfigTitle("debug", "Debug");

                addConfigKey(Config.MACHINE_SLOT_LOGGING, "Enable slot logging on quick-move action");
                addConfigKey(Config.MACHINE_SAFETY_CHECK, "Enable machine safety checker");

                addConfigTitle("solar_panels", "Solar Panels");

                addConfigKey(2, Config.SOLAR_PANEL_FE_GEN, "FE production every tick");
                addConfigKey(2, Config.SOLAR_PANEL_MAX_FE, "FE Capacity");
                addConfigKey(2, Config.SOLAR_PANEL_DISABLE_CHECK_SEE_SKY, "Disable condition to see the sky");

                addConfigTitle("machines", "Machines");

                addConfigTitle("electric_furnace", "Electric Furnace");

                addConfigKey(2, Config.ElectricFurnace.DISABLE_VANILLA,
                                "Disable Vanilla Smelting Recipes on Electric Furnace");
                addConfigKey(2, Config.ElectricFurnace.VANILLA_FE_COST,
                                "Base FE consumed every tick on Vanilla Smelting");
                addConfigKey(2, Config.ElectricFurnace.DISABLE_VANILLA_TICK_REDUCER,
                                "Disable Tick Reducer on Vanilla Smelting");
                addConfigKey(2, Config.ElectricFurnace.VANILLA_MIN_TICK_DELAY, "Vanilla Recipe Minimal Tick Delay");
                addConfigKey(2, Config.ElectricFurnace.VANILLA_PERCENTUAGE_TICK_DELAY,
                                "Vanilla Recipe Tick Delay reduction of total Tick Delay");

                addConfigTitle("framework", "Framework");

                addConfigKey(2, Config.Framework.BASE_FE_COST, "Base FE cost every tick");
                addConfigKey(2, Config.Framework.BASE_TICK_DELAY, "Base Tick delay");
                addConfigKey(2, Config.Framework.DISABLE_VANILLA, "Disable Vanilla Smelting Recipes on Framework");
                addConfigKey(2, Config.Framework.VANILLA_FE_COST, "Base FE consumed every tick on Vanilla Smelting");
                addConfigKey(2, Config.Framework.DISABLE_VANILLA_TICK_REDUCER,
                                "Disable Tick Reducer on Vanilla Smelting");
                addConfigKey(2, Config.Framework.VANILLA_MIN_TICK_DELAY, "Vanilla Recipe Minimal Tick Delay");
                addConfigKey(2, Config.Framework.VANILLA_PERCENTUAGE_TICK_DELAY,
                                "Vanilla Recipe Tick Delay reduction of total Tick Delay");

                // debug and misc

                add(MODULE_ID + ".gui.button.debug.active", "Deactive debug screen vision");
                add(MODULE_ID + ".gui.button.debug.deactive", "Active debug screen vision");

                add(MODULE_ID + ".gui.inventory.debug", TipColors.GOLD + "Player inventory slots");
                add(MODULE_ID + ".gui.energy.debug", TipColors.RED + "Machine energy storage");
                add(MODULE_ID + ".gui.fluid.debug", TipColors.BLUE + "Machine fluid storage");

                add(MODULE_ID + ".gui.upgrade.debug", TipColors.MAGENTA + "Machine upgrade slots");

                add(MODULE_ID + ".gui.slot.input.debug", TipColors.GREEN + "Machine input slot");
                add(MODULE_ID + ".gui.slot.extra.debug", TipColors.YELLOW + "Machine extra slot");
                add(MODULE_ID + ".gui.slot.output.debug", TipColors.CYAN + "Machine output slot");

                add(MODULE_ID + ".gui.progress.gen.debug", TipColors.GREEN + "Machine gen progress");

                add(MODULE_ID + ".gui.progress.recipe.debug", TipColors.LIGHT_BLUE + "Machine recipe progress");

                add(MODULE_ID + ".gui.progress.gen.title", "Generator Crafting");

                add(MODULE_ID + ".gui.progress.recipe.title", "Recipe Crafting");

                add(MODULE_ID + ".gui.progress.eta", "ETA : %s");

                add(MODULE_ID + ".jei.alias.addon.framework", "Framework Upgrades");

                add(MODULE_ID + ".gui.error.missing.jei", "This feature require JEI to work!");


        }

}
