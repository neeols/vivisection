package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.common.corpse.CorpseProcessingPlan;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessorKind;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.capability.impl.MultiblockRecipeLogic;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.recipes.Recipe;
import gregtech.api.util.GTTransferUtils;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockMetalCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.core.sound.GTSoundEvents;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MetaTileEntityVivisectionDissectionMachine extends RecipeMapMultiblockController {

    public MetaTileEntityVivisectionDissectionMachine(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, CorpseGTRecipeMaps.CORPSE_DISSECTION_RECIPES);
        this.recipeMapWorkable = new CorpseDissectionWorkable(this);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MetaTileEntityVivisectionDissectionMachine(metaTileEntityId);
    }

    @Override
    protected BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
            .aisle("XXX", "XXX", "XXX")
            .aisle("XXX", "X#X", "XXX")
            .aisle("XXX", "XSX", "XXX")
            .where('S', selfPredicate())
            .where('X', states(getCasingState()).setMinGlobalLimited(14).or(autoAbilities()))
            .where('#', air())
            .build();
    }

    protected IBlockState getCasingState() {
        return MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.STAINLESS_CLEAN);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.CLEAN_STAINLESS_STEEL_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return Textures.MULTIBLOCK_WORKABLE_OVERLAY;
    }

    @Override
    public SoundEvent getBreakdownSound() {
        return GTSoundEvents.BREAKDOWN_ELECTRICAL;
    }

    @Override
    public void addInformation(ItemStack stack, net.minecraft.world.World player, List<String> tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        tooltip.add(I18n.format("tooltip.vivisection.gt_corpse_dissection_machine"));
    }

    private static final class CorpseDissectionWorkable extends MultiblockRecipeLogic {

        private List<ItemStack> pendingOutputs = Collections.emptyList();

        private CorpseDissectionWorkable(RecipeMapMultiblockController tileEntity) {
            super(tileEntity);
        }

        @Override
        public boolean prepareRecipe(Recipe recipe, IItemHandlerModifiable inputInventory, IMultipleTankHandler inputFluidInventory) {
            CorpseProcessingPlan plan = CorpseGTSupport.buildPlan(inputInventory.getStackInSlot(0), CorpseProcessorKind.GT_DISSECTION);
            if (plan == null) {
                pendingOutputs = Collections.emptyList();
                return false;
            }
            List<ItemStack> outputs = CorpseGTSupport.flattenPlan(plan);
            if (!CorpseGTSupport.canFitMappedOutputs(getOutputInventory(), outputs)) {
                pendingOutputs = Collections.emptyList();
                return false;
            }
            pendingOutputs = outputs;
            boolean prepared = super.prepareRecipe(recipe, inputInventory, inputFluidInventory);
            if (!prepared) {
                pendingOutputs = Collections.emptyList();
            }
            return prepared;
        }

        @Override
        protected void setupRecipe(Recipe recipe) {
            super.setupRecipe(recipe);
            this.itemOutputs = copyStacks(pendingOutputs);
        }

        @Override
        protected void outputRecipeOutputs() {
            if (!CorpseGTSupport.insertMappedOutputs(getOutputInventory(), itemOutputs)) {
                GTTransferUtils.addItemsToItemHandler(getOutputInventory(), false, itemOutputs);
            }
        }

        @Override
        protected void completeRecipe() {
            super.completeRecipe();
            pendingOutputs = Collections.emptyList();
        }

        private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
            List<ItemStack> copies = new ArrayList<ItemStack>(stacks.size());
            for (ItemStack stack : stacks) {
                copies.add(stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
            }
            return copies;
        }
    }
}
