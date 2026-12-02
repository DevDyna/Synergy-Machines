package com.synergy.machines;

import com.devdyna.cakesticklib.api.config.ConfigUtils;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeBuilder;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.*;

public class Config {

        private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

        public static void register(ModContainer c) {
                core();
                BUILDER.comment("Machines").push("machines");
                generators();
                electricFurnace();
                framework();
                BUILDER.pop();
                debug();
                c.registerConfig(ModConfig.Type.SERVER, BUILDER.build());
        }

        public static IntValue SOLAR_PANEL_FE_GEN;
        public static IntValue SOLAR_PANEL_MAX_FE;
        public static BooleanValue SOLAR_PANEL_DISABLE_CHECK_SEE_SKY;
        public static BooleanValue SOLAR_PANEL_DISABLE_DAYTIME;

        public static IntValue MACHINE_MAX_FE;

        public static BooleanValue MACHINE_SLOT_LOGGING;
        public static BooleanValue MACHINE_SAFETY_CHECK;

        public static IntValue MACHINE_MAX_SPEED_UPGRADES_TYPE;
        public static IntValue MACHINE_MAX_ENERGY_EFFICIENCY_UPGRADES_TYPE;

        public static IntValue MACHINE_MAX_LUCK_UPGRADES_TYPE;
        public static IntValue MACHINE_MAX_FLUID_UPGRADES_TYPE;

        public static IntValue MACHINE_MINIMAL_TICK_DELAY;
        public static IntValue MACHINE_MINIMAL_FE_COST;

        public static IntValue MACHINE_MINIMAL_FLUID_COST;
        public static IntValue MACHINE_MAXIMAL_LUCK;

        public class ElectricFurnace {

                public static BooleanValue DISABLE_VANILLA;
                public static IntValue VANILLA_FE_COST;

                public static BooleanValue DISABLE_VANILLA_TICK_REDUCER;
                public static IntValue VANILLA_MIN_TICK_DELAY;
                public static IntValue VANILLA_PERCENTUAGE_TICK_DELAY;

        }

        public class Framework {

                public static IntValue BASE_FE_COST;
                public static IntValue BASE_TICK_DELAY;

                public static BooleanValue DISABLE_VANILLA;
                public static IntValue VANILLA_FE_COST;

                public static BooleanValue DISABLE_VANILLA_TICK_REDUCER;
                public static IntValue VANILLA_MIN_TICK_DELAY;
                public static IntValue VANILLA_PERCENTUAGE_TICK_DELAY;

        }

        private static void generators() {
                BUILDER.comment("Solar Panels").push("solar_panels");

                SOLAR_PANEL_FE_GEN = ConfigUtils.num(BUILDER, "FE production every tick",
                                "solar_panel_fe_gen", 256);

                SOLAR_PANEL_MAX_FE = ConfigUtils.num(BUILDER, "FE Capacity",
                                "solar_panel_fe_max", 10_000);

                SOLAR_PANEL_DISABLE_CHECK_SEE_SKY = ConfigUtils.bool(BUILDER, "Disable condition to see the sky",
                                "solar_panel_disable_seesky");

                BUILDER.pop();
        }

        private static void core() {

                BUILDER.comment("Base Machine and Upgrades").push("core");

                MACHINE_MAX_FE = ConfigUtils.num(BUILDER, "Base max energy stored",
                                "base_machine_max_fe", 160_000);

                MACHINE_MAX_SPEED_UPGRADES_TYPE = ConfigUtils.num(BUILDER,
                                "Max Speed Increaser Upgrade Types usable foreach machine",
                                "max_speed_upgrades", 4, 0, 16);

                MACHINE_MAX_ENERGY_EFFICIENCY_UPGRADES_TYPE = ConfigUtils.num(BUILDER,
                                "Max Energy Efficiency Upgrade Types usable foreach machine",
                                "max_energy_upgrades", 16, 0, 16);

                MACHINE_MAX_LUCK_UPGRADES_TYPE = ConfigUtils.num(BUILDER,
                                "Max Secondary Output Increaser Upgrade Types usable foreach machine",
                                "max_luck_upgrades", 4, 0, 16);

                MACHINE_MAX_FLUID_UPGRADES_TYPE = ConfigUtils.num(BUILDER,
                                "Max Fluid Efficiency Upgrade Types usable foreach machine",
                                "max_fluid_upgrades", 4, 0, 16);

                MACHINE_MINIMAL_TICK_DELAY = ConfigUtils.num(BUILDER, "Minimal tick delay based on upgrade installed",
                                "min_tick_rate", 1);

                MACHINE_MINIMAL_FE_COST = ConfigUtils.num(BUILDER, "Minimal Energy cost based on upgrade installed",
                                "min_fe_cost", 5);

                MACHINE_MINIMAL_FLUID_COST = ConfigUtils.num(BUILDER, "Minimal Fluid cost based on upgrade installed",
                                "min_mb_cost", 0, 0);
                MACHINE_MAXIMAL_LUCK = ConfigUtils.num(BUILDER, "Maximal Secondary Chance based on upgrade installed",
                                "max_luck", 100);

                BUILDER.pop();
        }

        private static void debug() {

                BUILDER.comment("Debug").push("debug");

                MACHINE_SLOT_LOGGING = ConfigUtils.bool(BUILDER,
                                "Enable slot logging on quick-move action",
                                "shift_slot_logging", false);

                MACHINE_SAFETY_CHECK = ConfigUtils.bool(BUILDER,
                                "Enable machine safety checker to prevent to soft-lock your world",
                                "ms_defender", true);

                BUILDER.pop();
        }

        private static void electricFurnace() {

                BUILDER.comment("Electric Furnace").push("electric_furnace");

                ElectricFurnace.DISABLE_VANILLA = ConfigUtils.bool(BUILDER,
                                "Disable Vanilla Smelting Recipes on Electric Furnace",
                                "electric_furnace_process_smelting");

                ElectricFurnace.VANILLA_FE_COST = ConfigUtils.num(BUILDER,
                                "Base FE consumed every tick on Vanilla Smelting",
                                "electric_furnace_vanilla_fe_cost", BaseMachineRecipeBuilder.DEFAULT_FE_COST);

                ElectricFurnace.DISABLE_VANILLA_TICK_REDUCER = ConfigUtils.bool(BUILDER,
                                "Disable Tick Reducer on Vanilla Smelting",
                                "electric_furnace_vanilla_disable_tick_reducer");

                ElectricFurnace.VANILLA_MIN_TICK_DELAY = ConfigUtils.num(BUILDER,
                                "Vanilla Recipe Mininal Tick Delay",
                                "electric_furnace_smelting_min_tick",
                                BaseMachineRecipeBuilder.DEFAULT_TICK_DURATION);

                ElectricFurnace.VANILLA_PERCENTUAGE_TICK_DELAY = ConfigUtils.num(BUILDER,
                                "Vanilla Recipe Tick Delay reduction of total Tick Delay",
                                "electric_furnace_vanilla_percentuage_tick_delay", 50, 0, 100);

                BUILDER.pop();
        }

        private static void framework() {

                BUILDER.comment("Framework").push("framework");

                Framework.BASE_FE_COST = ConfigUtils.num(BUILDER, "Base FE cost every tick",
                                "framework_base_fe", BaseMachineRecipeBuilder.DEFAULT_FE_COST * 4);

                Framework.BASE_TICK_DELAY = ConfigUtils.num(BUILDER, "Base Tick delay",
                                "framework_base_delay", BaseMachineRecipeBuilder.DEFAULT_TICK_DURATION / 2);

                Framework.DISABLE_VANILLA = ConfigUtils.bool(BUILDER,
                                "Disable Vanilla Smelting Recipes on Electric Furnace",
                                "framework_process_smelting");

                Framework.VANILLA_FE_COST = ConfigUtils.num(BUILDER,
                                "Base FE consumed every tick on Vanilla Smelting",
                                "framework_vanilla_fe_cost", BaseMachineRecipeBuilder.DEFAULT_FE_COST);

                Framework.DISABLE_VANILLA_TICK_REDUCER = ConfigUtils.bool(BUILDER,
                                "Disable Tick Reducer on Vanilla Smelting",
                                "framework_vanilla_disable_tick_reducer");

                Framework.VANILLA_MIN_TICK_DELAY = ConfigUtils.num(BUILDER,
                                "Vanilla Recipe Mininal Tick Delay",
                                "framework_smelting_min_tick",
                                BaseMachineRecipeBuilder.DEFAULT_TICK_DURATION);

                Framework.VANILLA_PERCENTUAGE_TICK_DELAY = ConfigUtils.num(BUILDER,
                                "Vanilla Recipe Tick Delay reduction of total Tick Delay",
                                "framework_vanilla_percentuage_tick_delay", 50, 0, 100);

                BUILDER.pop();

        }

}