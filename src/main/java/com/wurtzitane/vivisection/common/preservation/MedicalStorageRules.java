package com.wurtzitane.vivisection.common.preservation;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.List;

public final class MedicalStorageRules {

    private MedicalStorageRules() {
    }

    public static boolean canStoreInOrganBox(ItemStack stack) {
        return !stack.isEmpty() && OrganManager.hasEntry(stack);
    }

    public static boolean canStoreInFridge(ItemStack stack) {
        return canStoreByTags(stack, CCConfig.INSTANCE.getData().storage.fridgeAcceptedTags);
    }

    public static boolean canStoreInFreezer(ItemStack stack) {
        return canStoreByTags(stack, CCConfig.INSTANCE.getData().storage.freezerAcceptedTags);
    }

    public static boolean canStore(ItemStack stack, MedicalStorageTier tier) {
        switch (tier) {
            case ORGAN_BOX:
                return canStoreInOrganBox(stack);
            case FRIDGE:
                return ScriptedStorageAcceptance.allows(stack, tier) || canStoreInFridge(stack);
            case FREEZER:
            case GT_SUPER_FREEZER:
            case GT_QUANTUM_FREEZER:
                return ScriptedStorageAcceptance.allows(stack, tier) || canStoreInFreezer(stack);
            case NONE:
            default:
                return false;
        }
    }

    public static float getPreservationRate(MedicalStorageTier tier) {
        switch (tier) {
            case ORGAN_BOX:
                return CCConfig.INSTANCE.ORGAN_BOX_PRESERVATION_RATE;
            case FRIDGE:
                return CCConfig.INSTANCE.ORGAN_FRIDGE_PRESERVATION_RATE;
            case FREEZER:
                return CCConfig.INSTANCE.ORGAN_FREEZER_PRESERVATION_RATE;
            case GT_SUPER_FREEZER:
            case GT_QUANTUM_FREEZER:
                return CCConfig.INSTANCE.GT_FREEZER_PRESERVATION_RATE;
            case NONE:
            default:
                return CCConfig.INSTANCE.NORMAL_PRESERVATION_RATE;
        }
    }

    private static boolean canStoreByTags(ItemStack stack, List<String> tagIds) {
        if (stack.isEmpty()) {
            return false;
        }
        if (OrganManager.hasEntry(stack)) {
            return true;
        }
        if (tagIds == null) {
            return false;
        }
        for (String rawTagId : tagIds) {
            ResourceLocation tagId = parseTag(rawTagId);
            if (tagId != null && CCStaticData.getItemTagManager().matches(tagId, stack)) {
                return true;
            }
        }
        return false;
    }

    private static ResourceLocation parseTag(String rawTagId) {
        if (rawTagId == null || rawTagId.isEmpty()) {
            return null;
        }
        return new ResourceLocation(rawTagId);
    }
}
