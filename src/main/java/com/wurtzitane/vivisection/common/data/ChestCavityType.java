package com.wurtzitane.vivisection.common.data;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.Random;

public interface ChestCavityType {

    ResourceLocation getId();

    Map<ResourceLocation, Float> getDefaultOrganScores();

    float getDefaultOrganScore(ResourceLocation scoreId);

    Map<ResourceLocation, Float> getDefaultOrganPowers();

    float getDefaultOrganPower(ResourceLocation powerId);

    ChestCavityInventory getDefaultChestCavity();

    boolean isSlotForbidden(int index);

    void fillChestCavityInventory(ChestCavityInventory chestCavity);

    boolean isOpenable(ChestCavityInstance instance);

    void setOrganCompatibility(ChestCavityInstance instance);

    void loadBaseOrganScores(Map<ResourceLocation, Float> organScores);

    OrganData catchExceptionalOrgan(ItemStack slot);

    boolean isBossChestCavity();

    boolean isPlayerChestCavity();

    float getDropRateMultiplier();

    float getHeartBleedCap();

    List<ItemStack> generateLootDrops(Random random, int looting);

    void onDeath(ChestCavityInstance instance);
}
