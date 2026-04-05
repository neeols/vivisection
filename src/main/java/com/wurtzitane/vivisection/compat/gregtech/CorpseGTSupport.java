package com.wurtzitane.vivisection.compat.gregtech;

import com.wurtzitane.vivisection.common.corpse.CorpseDefinition;
import com.wurtzitane.vivisection.common.corpse.CorpseItemUtil;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessingPlan;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessingService;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessorKind;
import com.wurtzitane.vivisection.common.corpse.CorpseSnapshot;
import com.wurtzitane.vivisection.common.enchantment.BiologicalOutcomeContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class CorpseGTSupport {

    static final int CORPSE_OUTPUT_SLOTS = 36;
    static final int AUXILIARY_OUTPUT_SLOTS = 18;
    static final int TOTAL_OUTPUT_SLOTS = CORPSE_OUTPUT_SLOTS + AUXILIARY_OUTPUT_SLOTS;
    static final ResourceLocation NULL_TYPE_ID = new ResourceLocation("chestcavity", "types/null.json");

    private CorpseGTSupport() {
    }

    static CorpseProcessingPlan buildPlan(ItemStack corpseStack, CorpseProcessorKind processorKind) {
        CorpseSnapshot snapshot = CorpseItemUtil.getSnapshot(corpseStack);
        if (snapshot == null) {
            return null;
        }
        CorpseProcessingPlan plan = CorpseProcessingService.buildPlan(snapshot, processorKind);
        return plan.getAuxiliaryOutputs().size() > AUXILIARY_OUTPUT_SLOTS ? null : plan;
    }

    static ItemStack createPreviewCorpseStack(CorpseDefinition definition) {
        return CorpseItemUtil.createCorpseStack(
            new CorpseSnapshot(
                definition.getId(),
                definition.getEntityId(),
                null,
                humanize(definition.getEntityId()),
                null,
                NULL_TYPE_ID,
                false,
                new NBTTagList(),
                new NBTTagCompound(),
                null,
                null,
                0L,
                definition.getId().toString().hashCode(),
                Collections.<ItemStack>emptyList(),
                BiologicalOutcomeContext.EMPTY
            )
        );
    }

    static List<ItemStack> flattenPlan(CorpseProcessingPlan plan) {
        List<ItemStack> outputs = new ArrayList<ItemStack>(TOTAL_OUTPUT_SLOTS);
        for (int i = 0; i < CORPSE_OUTPUT_SLOTS; i++) {
            ItemStack stack = i < plan.getChestCavityOutputs().size() ? plan.getChestCavityOutputs().get(i) : ItemStack.EMPTY;
            outputs.add(stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        for (int i = 0; i < AUXILIARY_OUTPUT_SLOTS; i++) {
            ItemStack stack = i < plan.getAuxiliaryOutputs().size() ? plan.getAuxiliaryOutputs().get(i) : ItemStack.EMPTY;
            outputs.add(stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return outputs;
    }

    static List<ItemStack> nonEmpty(List<ItemStack> outputs) {
        List<ItemStack> filtered = new ArrayList<ItemStack>();
        for (ItemStack stack : outputs) {
            if (stack != null && !stack.isEmpty()) {
                filtered.add(stack.copy());
            }
        }
        return filtered;
    }

    static boolean canFitMappedOutputs(IItemHandlerModifiable outputInventory, List<ItemStack> outputs) {
        if (outputInventory.getSlots() < outputs.size()) {
            return false;
        }
        for (int i = 0; i < outputs.size(); i++) {
            ItemStack planned = outputs.get(i);
            if (planned == null || planned.isEmpty()) {
                continue;
            }
            ItemStack existing = outputInventory.getStackInSlot(i);
            if (existing.isEmpty()) {
                continue;
            }
            if (!ItemStack.areItemsEqual(existing, planned)
                || !ItemStack.areItemStackTagsEqual(existing, planned)
                || !existing.areCapsCompatible(planned)) {
                return false;
            }
            int limit = Math.min(existing.getMaxStackSize(), outputInventory.getSlotLimit(i));
            if (existing.getCount() + planned.getCount() > limit) {
                return false;
            }
        }
        return true;
    }

    static boolean insertMappedOutputs(IItemHandlerModifiable outputInventory, List<ItemStack> outputs) {
        if (!canFitMappedOutputs(outputInventory, outputs)) {
            return false;
        }
        for (int i = 0; i < outputs.size(); i++) {
            ItemStack planned = outputs.get(i);
            if (planned == null || planned.isEmpty()) {
                continue;
            }
            ItemStack existing = outputInventory.getStackInSlot(i);
            if (existing.isEmpty()) {
                outputInventory.setStackInSlot(i, planned.copy());
            } else {
                ItemStack merged = existing.copy();
                merged.grow(planned.getCount());
                outputInventory.setStackInSlot(i, merged);
            }
        }
        return true;
    }

    private static String humanize(ResourceLocation entityId) {
        String path = entityId == null ? "corpse" : entityId.getPath();
        String[] parts = path.split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.length() == 0 ? "Corpse" : builder.toString();
    }
}
