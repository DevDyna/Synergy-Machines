package com.synergy.machines.init.builders.framework.recipe.generator;

import java.util.List;
import java.util.Optional;

import com.devdyna.cakesticklib.api.recipe.recipeInput.MixedInput;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.synergy.machines.api.MachineType;
import com.synergy.machines.api.machine.*;
import com.synergy.machines.api.machine.recipe.BaseMachineRecipeType;
import com.synergy.machines.init.types.zMachines;
import com.synergy.machines.init.types.zRecipeTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class FrameGenRecipeType extends BaseMachineRecipeType<MixedInput.DualFluidWithItem> {

    private SizedFluidIngredient left;
    private SizedFluidIngredient right;
    private SizedIngredient catalyst;
    private ItemStackTemplate output;

    public FrameGenRecipeType(int ticks, int energy, SizedFluidIngredient left, SizedFluidIngredient right,
            SizedIngredient catalyst, ItemStackTemplate output) {
        this.ticks = ticks;
        this.energy = energy;
        this.left = left;
        this.right = right;
        this.catalyst = catalyst;
        this.output = output;
    }

    public static FrameGenRecipeType of(int ticks, int energy, SizedFluidIngredient left, SizedFluidIngredient right,
            SizedIngredient catalyst, ItemStackTemplate output) {
        return new FrameGenRecipeType(ticks, energy, left, right, catalyst, output);
    }

    @Override
    public MachineType<? extends BaseMachineBlock, ? extends BaseMachineBE, ? extends BaseMachineMenu, ? extends BaseMachineRecipeType<MixedInput.DualFluidWithItem>> getMachine() {
        return null;
    }

    @Deprecated
    @Override
    public ItemStack assemble(MixedInput.DualFluidWithItem input) {
        return output.create();
    }

    @Override
    public ItemLike getToastIcon() {
        return zMachines.FRAMEWORK.item().get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return Registry.register(BuiltInRegistries.RECIPE_BOOK_CATEGORY, zMachines.FRAMEWORK.id() + "_generator",
                new RecipeBookCategory());
    }

    @Override
    public String group() {
        return zMachines.FRAMEWORK.id();
    }

    @Override
    public RecipeType<? extends Recipe<MixedInput.DualFluidWithItem>> getType() {
        return zRecipeTypes.FRAMEWORK_GENERATOR.getType();
    }

    @Override
    public RecipeSerializer<? extends Recipe<MixedInput.DualFluidWithItem>> getSerializer() {
        return zRecipeTypes.FRAMEWORK_GENERATOR.getSerializer();
    }

    public SizedFluidIngredient getFluidLeft() {
        return left;
    }

    public SizedFluidIngredient getFluidRight() {
        return right;
    }

    public ItemStackTemplate getOutput() {
        return output;
    }

    public SizedIngredient getCatalyst() {
        return catalyst;
    }

    @Override
    public List<SizedIngredient> getMachineItems() {
        return getCatalyst() == null ? List.of() : List.of(getCatalyst());
    }

    @Override
    public List<SizedFluidIngredient> getMachineFluids() {
        return List.of(getFluidLeft(), getFluidRight());
    }

    @Override
    public List<ItemStack> getRecipeItemsInput(MixedInput.DualFluidWithItem recipe) {
        return getCatalyst() == null ? List.of() : List.of(recipe.item());
    }

    @Override
    public List<FluidStack> getRecipeFluidsInput(MixedInput.DualFluidWithItem recipe) {
        return List.of(recipe.left(), recipe.right());
    }

    @Override
    public List<ItemStackTemplate> getRecipeItemsOutput() {
        return List.of(getOutput());
    }

    @Override
    public List<FluidStackTemplate> getRecipeFluidsOutput() {
        return List.of();
    }

    public static final RecipeSerializer<FrameGenRecipeType> serializer() {
        return new RecipeSerializer<>(CODEC, STREAM_CODEC);
    }

    public static final MapCodec<FrameGenRecipeType> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("ticks").forGetter(FrameGenRecipeType::getTime),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("energy").forGetter(FrameGenRecipeType::getEnergy),

            SizedFluidIngredient.CODEC.fieldOf("left").forGetter(FrameGenRecipeType::getFluidLeft),
            SizedFluidIngredient.CODEC.fieldOf("right").forGetter(FrameGenRecipeType::getFluidRight),
            SizedIngredient.NESTED_CODEC.optionalFieldOf("catalyst")
                    .forGetter(r -> Optional.ofNullable(r.getCatalyst())),

            ItemStackTemplate.CODEC.fieldOf("result").forGetter(FrameGenRecipeType::getOutput))
            .apply(inst, (t, e, l, r, c, o) -> new FrameGenRecipeType(t, e, l, r, c.orElse(null), o)));

    public static final StreamCodec<RegistryFriendlyByteBuf, FrameGenRecipeType> STREAM_CODEC = StreamCodec
            .composite(
                    ByteBufCodecs.INT, FrameGenRecipeType::getTime,
                    ByteBufCodecs.INT, FrameGenRecipeType::getEnergy,
                    SizedFluidIngredient.STREAM_CODEC, FrameGenRecipeType::getFluidLeft,
                    SizedFluidIngredient.STREAM_CODEC, FrameGenRecipeType::getFluidRight,
                    ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC), r -> Optional.ofNullable(r.getCatalyst()),
                    ItemStackTemplate.STREAM_CODEC, FrameGenRecipeType::getOutput,
                    (t, e, l, r, c, o) -> new FrameGenRecipeType(t, e, l, r, c.orElse(null), o));

}
