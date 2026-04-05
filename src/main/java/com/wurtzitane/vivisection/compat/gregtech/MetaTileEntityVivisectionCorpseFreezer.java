package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.common.corpse.CorpseProcessingPlan;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessorKind;
import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.capability.impl.AbstractRecipeLogic;
import gregtech.api.capability.impl.RecipeLogicEnergy;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.util.GTTransferUtils;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.metatileentities.electric.SimpleMachineMetaTileEntityResizable;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MetaTileEntityVivisectionCorpseFreezer extends SimpleMachineMetaTileEntityResizable {

    private final int vivisectionTier;

    public MetaTileEntityVivisectionCorpseFreezer(ResourceLocation metaTileEntityId, int tier) {
        super(
            metaTileEntityId,
            CorpseGTRecipeMaps.CORPSE_FREEZER_RECIPES,
            1,
            CorpseGTSupport.TOTAL_OUTPUT_SLOTS,
            Textures.VACUUM_FREEZER_OVERLAY,
            tier
        );
        this.vivisectionTier = tier;
    }

    @Override
    protected AbstractRecipeLogic createWorkable(RecipeMap<?> recipeMap) {
        return new CorpseFreezerRecipeLogic(this, recipeMap);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MetaTileEntityVivisectionCorpseFreezer(metaTileEntityId, vivisectionTier);
    }

    @Override
    public void addInformation(ItemStack stack, World player, List<String> tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        tooltip.add(I18n.format("tooltip.vivisection.gt_corpse_freezer"));
    }

    private static final class CorpseFreezerRecipeLogic extends RecipeLogicEnergy {

        private List<ItemStack> pendingOutputs = Collections.emptyList();

        private CorpseFreezerRecipeLogic(MetaTileEntityVivisectionCorpseFreezer tileEntity, RecipeMap<?> recipeMap) {
            super(tileEntity, recipeMap, () -> tileEntity.energyContainer);
            setMaximumOverclockVoltage(getMaxVoltage());
        }

        @Override
        public boolean prepareRecipe(Recipe recipe, IItemHandlerModifiable inputInventory, IMultipleTankHandler inputFluidInventory) {
            CorpseProcessingPlan plan = CorpseGTSupport.buildPlan(inputInventory.getStackInSlot(0), CorpseProcessorKind.GT_FREEZER);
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
