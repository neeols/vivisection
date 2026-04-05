package com.wurtzitane.vivisection.common.corpse;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.data.ChestCavityType;
import com.wurtzitane.vivisection.common.data.ChestCavityTypes;
import com.wurtzitane.vivisection.common.data.EntityAssignmentManager;
import com.wurtzitane.vivisection.common.enchantment.BiologicalOutcomeContext;
import com.wurtzitane.vivisection.common.enchantment.CCEnchantmentUtil;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.inventory.ChestCavityInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class CorpseProcessingService {

    private CorpseProcessingService() {
    }

    public static CorpseProcessingPlan buildPlan(CorpseSnapshot snapshot, CorpseProcessorKind processorKind) {
        CorpseDefinition definition = CorpseDefinitionManager.get(snapshot.getDefinitionId());
        if (definition == null) {
            definition = CorpseDefinitionManager.getForEntity(snapshot.getEntityId());
        }
        if (definition == null) {
            throw new IllegalStateException("No corpse definition registered for " + snapshot.getEntityId());
        }

        List<ItemStack> chestOutputs = buildChestCavityOutputs(snapshot.getInventoryTag());
        BiologicalOutcomeContext outcomeContext = snapshot.getOutcomeContext();
        if (outcomeContext.hasRecoveryEffects()) {
            chestOutputs = CCEnchantmentUtil.applyRecoveryOutcome(
                outcomeContext,
                chestOutputs,
                snapshotEntityWorld(snapshot),
                new Random(snapshot.getProcessingSeed() ^ 0x4D8A65B1L)
            );
        }
        List<ItemStack> auxiliaryOutputs = new ArrayList<ItemStack>();
        auxiliaryOutputs.addAll(definition.getDeterministicOutputs());
        auxiliaryOutputs.addAll(snapshot.getCapturedOutputs());
        auxiliaryOutputs.addAll(rollRareOutputs(snapshot, definition, processorKind));
        if (outcomeContext.hasRecoveryEffects()) {
            auxiliaryOutputs = CCEnchantmentUtil.applyRecoveryOutcome(
                outcomeContext,
                auxiliaryOutputs,
                snapshotEntityWorld(snapshot),
                new Random(snapshot.getProcessingSeed() ^ 0x1B6E4C2FL)
            );
            ItemStack grossYield = CCEnchantmentUtil.createGrossYieldBonus(
                outcomeContext,
                snapshot.getEntityId(),
                new Random(snapshot.getProcessingSeed() ^ 0x6E1F9A43L)
            );
            if (grossYield != null && !grossYield.isEmpty()) {
                auxiliaryOutputs.add(grossYield);
            }
        }
        return new CorpseProcessingPlan(
            chestOutputs,
            mergeStacks(auxiliaryOutputs),
            definition.getProcessorProfile()
        );
    }

    public static CorpseProcessingPlan buildPreviewPlan(CorpseDefinition definition, CorpseProcessorKind processorKind) {
        if (definition == null) {
            throw new IllegalArgumentException("definition");
        }
        List<ItemStack> chestOutputs = previewChestCavityOutputs(definition.getEntityId());
        List<ItemStack> auxiliaryOutputs = new ArrayList<ItemStack>();
        auxiliaryOutputs.addAll(definition.getDeterministicOutputs());
        auxiliaryOutputs.addAll(previewRareOutputs(definition));
        return new CorpseProcessingPlan(
            chestOutputs,
            mergeStacks(auxiliaryOutputs),
            definition.getProcessorProfile()
        );
    }

    public static List<ItemStack> buildChestCavityOutputs(NBTTagList inventoryTag) {
        ChestCavityInventory inventory = new ChestCavityInventory();
        inventory.runWithoutCallbacks(() -> inventory.readFromNbt(inventoryTag));
        List<ItemStack> outputs = new ArrayList<ItemStack>(ChestCavityInventory.PHYSICAL_SIZE);
        for (int i = 0; i < ChestCavityInventory.PHYSICAL_SIZE; i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            outputs.add(stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return outputs;
    }

    public static List<ItemStack> mergeStacks(List<ItemStack> rawStacks) {
        if (rawStacks == null || rawStacks.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, ItemStack> merged = new LinkedHashMap<String, ItemStack>();
        for (ItemStack stack : rawStacks) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            String key = stack.getItem().getRegistryName() + "#" + stack.getMetadata() + "#" + String.valueOf(stack.getTagCompound());
            ItemStack existing = merged.get(key);
            if (existing == null) {
                merged.put(key, stack.copy());
                continue;
            }
            int remaining = stack.getCount();
            while (remaining > 0) {
                int room = existing.getMaxStackSize() - existing.getCount();
                if (room <= 0) {
                    ItemStack split = stack.copy();
                    int splitCount = Math.min(remaining, split.getMaxStackSize());
                    split.setCount(splitCount);
                    merged.put(key + ":split:" + merged.size(), split);
                    remaining -= splitCount;
                } else {
                    int moved = Math.min(room, remaining);
                    existing.grow(moved);
                    remaining -= moved;
                }
            }
        }
        List<ItemStack> outputs = new ArrayList<ItemStack>(merged.size());
        for (ItemStack mergedStack : merged.values()) {
            outputs.add(mergedStack.copy());
        }
        return outputs;
    }

    private static List<ItemStack> rollRareOutputs(
        CorpseSnapshot snapshot,
        CorpseDefinition definition,
        CorpseProcessorKind processorKind
    ) {
        List<CorpseOutputEntry> rareOutputs = getEffectiveRareOutputs(definition, snapshot.getEntityId());
        if (rareOutputs.isEmpty()) {
            return Collections.emptyList();
        }
        Random random = new Random(
            snapshot.getProcessingSeed()
                ^ definition.getId().toString().hashCode()
                ^ ((long) processorKind.ordinal() << 32)
        );
        List<CorpseOutputEntry> sortedOutputs = new ArrayList<CorpseOutputEntry>(rareOutputs);
        sortedOutputs.sort(Comparator.comparing(CorpseOutputEntry::getTier));
        List<ItemStack> outputs = new ArrayList<ItemStack>(sortedOutputs.size());
        for (CorpseOutputEntry entry : sortedOutputs) {
            if (entry.getNumerator() <= 0) {
                continue;
            }
            if (entry.isGuaranteed() || Math.floorMod(random.nextLong(), entry.getDenominator()) < entry.getNumerator()) {
                outputs.add(entry.getStack());
            }
        }
        return outputs;
    }

    private static List<ItemStack> previewChestCavityOutputs(ResourceLocation entityId) {
        EntityAssignmentManager assignmentManager = CCStaticData.getEntityAssignmentManager();
        ResourceLocation typeId = assignmentManager.getAssignedType(entityId);
        ChestCavityType chestCavityType = typeId == null ? null : ChestCavityTypes.getType(typeId);
        if (chestCavityType == null) {
            return Collections.nCopies(ChestCavityInventory.PHYSICAL_SIZE, ItemStack.EMPTY);
        }
        List<ItemStack> outputs = new ArrayList<ItemStack>(ChestCavityInventory.PHYSICAL_SIZE);
        ChestCavityInventory inventory = chestCavityType.getDefaultChestCavity();
        for (int i = 0; i < ChestCavityInventory.PHYSICAL_SIZE; i++) {
            ItemStack stack = inventory.getPhysicalStack(i);
            outputs.add(stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return outputs;
    }

    private static List<ItemStack> previewRareOutputs(CorpseDefinition definition) {
        List<CorpseOutputEntry> rareOutputs = getEffectiveRareOutputs(definition, definition.getEntityId());
        if (rareOutputs.isEmpty()) {
            return Collections.emptyList();
        }
        List<CorpseOutputEntry> sortedOutputs = new ArrayList<CorpseOutputEntry>(rareOutputs);
        sortedOutputs.sort(Comparator.comparing(CorpseOutputEntry::getTier));
        List<ItemStack> outputs = new ArrayList<ItemStack>(sortedOutputs.size());
        for (CorpseOutputEntry entry : sortedOutputs) {
            outputs.add(entry.getStack());
        }
        return outputs;
    }

    private static List<CorpseOutputEntry> getEffectiveRareOutputs(CorpseDefinition definition, ResourceLocation entityId) {
        List<CorpseOutputEntry> rareOutputs = new ArrayList<CorpseOutputEntry>(definition.getRareOutputs());
        if (isPlayerEntity(entityId) && !containsClavicleOutput(rareOutputs)) {
            rareOutputs.add(
                new CorpseOutputEntry(
                    new ItemStack(CCItems.CLAVICLE),
                    CCConfig.INSTANCE.PLAYER_CLAVICLE_CHANCE_NUMERATOR,
                    CCConfig.INSTANCE.PLAYER_CLAVICLE_CHANCE_DENOMINATOR,
                    CorpseOutputTier.RARE
                )
            );
        }
        return rareOutputs;
    }

    private static boolean containsClavicleOutput(List<CorpseOutputEntry> rareOutputs) {
        for (CorpseOutputEntry entry : rareOutputs) {
            ItemStack stack = entry.getStack();
            if (!stack.isEmpty() && stack.getItem() == CCItems.CLAVICLE) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPlayerEntity(ResourceLocation entityId) {
        return entityId != null && "minecraft:player".equals(entityId.toString());
    }

    private static net.minecraft.world.World snapshotEntityWorld(CorpseSnapshot snapshot) {
        net.minecraft.server.MinecraftServer server =
            net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance();
        return server == null ? null : server.getEntityWorld();
    }
}
