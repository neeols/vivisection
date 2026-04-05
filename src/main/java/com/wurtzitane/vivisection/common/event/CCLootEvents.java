package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.corpse.CorpseDeathTracker;
import com.wurtzitane.vivisection.common.corpse.CorpseItemUtil;
import com.wurtzitane.vivisection.common.corpse.CorpseProcessingService;
import com.wurtzitane.vivisection.common.corpse.CorpseSnapshot;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.entity.EntityCorpseDrop;
import com.wurtzitane.vivisection.common.enchantment.BiologicalOutcomeContext;
import com.wurtzitane.vivisection.common.enchantment.CCEnchantmentUtil;
import com.wurtzitane.vivisection.common.init.CCItems;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.recipe.SalvageRecipe;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootEntryTable;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.conditions.RandomChance;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CCLootEvents {

    private static final ResourceLocation DESERT_PYRAMID_LOOT = new ResourceLocation("minecraft", "chests/desert_pyramid");
    private static final ResourceLocation SIMPLE_DUNGEON_LOOT = new ResourceLocation("minecraft", "chests/simple_dungeon");
    private static final ResourceLocation STRONGHOLD_LIBRARY_LOOT = new ResourceLocation("minecraft", "chests/stronghold_library");
    private static final ResourceLocation STRONGHOLD_CORRIDOR_LOOT = new ResourceLocation("minecraft", "chests/stronghold_corridor");
    private static final ResourceLocation WOODLAND_MANSION_LOOT = new ResourceLocation("minecraft", "chests/woodland_mansion");
    private static final ResourceLocation TOMOPHOBIA_BOOK_LOOT = new ResourceLocation(Tags.MOD_ID, "enchantments/tomophobia");
    private static final ResourceLocation MALPRACTICE_BOOK_LOOT = new ResourceLocation(Tags.MOD_ID, "enchantments/malpractice");
    private static final ResourceLocation BUTCHERING_TOOL_TAG = new ResourceLocation("chestcavity", "butchering_tool");
    private static final ResourceLocation SALVAGEABLE_TAG = new ResourceLocation("chestcavity", "salvageable");

    private static List<SalvageRecipe> salvageRecipes;

    private CCLootEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }

        if (CorpseDeathTracker.peek(event.getEntityLiving()) != null) {
            replaceDropsWithCorpse(event);
            return;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityLiving());
        BiologicalOutcomeContext outcomeContext = BiologicalOutcomeContext.fromDamageSource(event.getSource());
        applyOutcomeToExistingOrganDrops(event, outcomeContext);

        EntityLivingBase killer = resolveKiller(event.getSource());
        if (killer instanceof EntityPlayer && !chestCavity.isOpened()) {
            addGeneratedOrganLoot(event, chestCavity, outcomeContext);
        }
        if (killer != null) {
            if (isButcheringTool(killer.getHeldItemMainhand())) {
                salvageDrops(event, outcomeContext, chestCavity.getResolution().getEntityId());
            }
        }
    }

    private static boolean replaceDropsWithCorpse(LivingDropsEvent event) {
        CorpseSnapshot pendingSnapshot = CorpseDeathTracker.consume(event.getEntityLiving());
        if (pendingSnapshot == null) {
            return false;
        }

        List<ItemStack> capturedDrops = new ArrayList<ItemStack>(event.getDrops().size());
        for (EntityItem entityItem : event.getDrops()) {
            ItemStack stack = entityItem.getItem();
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack captured = stack.copy();
            ParasiteUtil.onDecayConversion(captured, event.getEntityLiving().world);
            capturedDrops.add(captured);
        }
        capturedDrops = CorpseProcessingService.mergeStacks(capturedDrops);

        event.getDrops().clear();
        ItemStack corpseStack = CorpseItemUtil.createCorpseStack(pendingSnapshot.withCapturedOutputs(capturedDrops));
        addDrop(event, corpseStack);
        return true;
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (DESERT_PYRAMID_LOOT.equals(event.getName())) {
            event.getTable().addPool(
                new LootPool(
                    new LootEntry[]{
                        new LootEntryItem(
                            CCItems.ROTTEN_RIB,
                            1,
                            0,
                            new net.minecraft.world.storage.loot.functions.LootFunction[0],
                            new LootCondition[]{new RandomChance(0.25F)},
                            Tags.MOD_ID + ":desert_pyramid_rotten_rib_bundle"
                        )
                    },
                    new LootCondition[0],
                    new RandomValueRange(4.0F),
                    new RandomValueRange(0.0F),
                    Tags.MOD_ID + ":desert_pyramid_rotten_rib_bundle"
                )
            );
            event.getTable().addPool(
                new LootPool(
                    new LootEntry[]{
                        new LootEntryItem(
                            CCItems.ROTTEN_RIB,
                            1,
                            0,
                            new net.minecraft.world.storage.loot.functions.LootFunction[0],
                            new LootCondition[]{new RandomChance(0.3F)},
                            Tags.MOD_ID + ":desert_pyramid_rotten_rib_bonus"
                        )
                    },
                    new LootCondition[0],
                    new RandomValueRange(1.0F),
                    new RandomValueRange(0.0F),
                    Tags.MOD_ID + ":desert_pyramid_rotten_rib_bonus"
                )
            );
        }

        if (STRONGHOLD_LIBRARY_LOOT.equals(event.getName())) {
            injectBookTable(event, TOMOPHOBIA_BOOK_LOOT, "stronghold_library_tomophobia", 0.12F);
        }
        if (WOODLAND_MANSION_LOOT.equals(event.getName())) {
            injectBookTable(event, TOMOPHOBIA_BOOK_LOOT, "woodland_mansion_tomophobia", 0.10F);
        }
        if (SIMPLE_DUNGEON_LOOT.equals(event.getName())) {
            injectBookTable(event, MALPRACTICE_BOOK_LOOT, "simple_dungeon_malpractice", 0.14F);
        }
        if (STRONGHOLD_CORRIDOR_LOOT.equals(event.getName())) {
            injectBookTable(event, MALPRACTICE_BOOK_LOOT, "stronghold_corridor_malpractice", 0.10F);
        }
    }

    private static void addGeneratedOrganLoot(
        LivingDropsEvent event,
        ChestCavityInstance chestCavity,
        BiologicalOutcomeContext outcomeContext
    ) {
        EntityLivingBase killer = resolveKiller(event.getSource());
        if (killer == null) {
            return;
        }

        int lootingLevel = EnchantmentHelper.getLootingModifier(killer);
        if (isButcheringTool(killer.getHeldItemMainhand())) {
            lootingLevel = 10 + (10 * lootingLevel);
        }

        for (ItemStack lootStack : chestCavity.getChestCavityType().generateLootDrops(event.getEntityLiving().getRNG(), lootingLevel)) {
            addDrop(
                event,
                CCEnchantmentUtil.applyRecoveryOutcome(
                    outcomeContext,
                    lootStack,
                    event.getEntityLiving().world,
                    event.getEntityLiving().getRNG()
                )
            );
        }
        ItemStack grossYield = CCEnchantmentUtil.createGrossYieldBonus(
            outcomeContext,
            chestCavity.getResolution().getEntityId(),
            event.getEntityLiving().getRNG()
        );
        if (grossYield != null && !grossYield.isEmpty()) {
            addDrop(event, grossYield);
        }
    }

    private static void salvageDrops(
        LivingDropsEvent event,
        BiologicalOutcomeContext outcomeContext,
        ResourceLocation entityId
    ) {
        Map<SalvageRecipe, Integer> salvageCounts = new LinkedHashMap<SalvageRecipe, Integer>();
        Iterator<EntityItem> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            EntityItem entityItem = iterator.next();
            ItemStack stack = entityItem.getItem();
            if (stack.isEmpty() || !isSalvageable(stack)) {
                continue;
            }
            for (SalvageRecipe recipe : getSalvageRecipes()) {
                if (recipe.getInput().matches(stack)) {
                    salvageCounts.put(recipe, Integer.valueOf(salvageCounts.getOrDefault(recipe, Integer.valueOf(0)).intValue() + stack.getCount()));
                    iterator.remove();
                    break;
                }
            }
        }

        for (Map.Entry<SalvageRecipe, Integer> entry : salvageCounts.entrySet()) {
            int craftedSets = entry.getValue().intValue() / entry.getKey().getRequired();
            if (craftedSets <= 0) {
                continue;
            }
            ItemStack output = entry.getKey().getRecipeOutput();
            output.setCount(output.getCount() * craftedSets);
            output = CCEnchantmentUtil.applyRecoveryOutcome(
                outcomeContext,
                output,
                event.getEntityLiving().world,
                event.getEntityLiving().getRNG()
            );
            addSplitDrops(event, output);
        }
        ItemStack grossYield = CCEnchantmentUtil.createGrossYieldBonus(
            outcomeContext,
            entityId,
            event.getEntityLiving().getRNG()
        );
        if (grossYield != null && !grossYield.isEmpty()) {
            addDrop(event, grossYield);
        }
    }

    private static List<SalvageRecipe> getSalvageRecipes() {
        if (salvageRecipes != null) {
            return salvageRecipes;
        }
        List<SalvageRecipe> recipes = new ArrayList<SalvageRecipe>();
        for (IRecipe recipe : ForgeRegistries.RECIPES.getValuesCollection()) {
            if (recipe instanceof SalvageRecipe) {
                recipes.add((SalvageRecipe) recipe);
            }
        }
        salvageRecipes = Collections.unmodifiableList(recipes);
        return salvageRecipes;
    }

    private static EntityLivingBase resolveKiller(DamageSource source) {
        Entity trueSource = source.getTrueSource();
        return trueSource instanceof EntityLivingBase ? (EntityLivingBase) trueSource : null;
    }

    private static boolean isButcheringTool(ItemStack stack) {
        CCStaticData.load();
        return !stack.isEmpty() && CCStaticData.getItemTagManager().matches(BUTCHERING_TOOL_TAG, stack);
    }

    private static boolean isSalvageable(ItemStack stack) {
        CCStaticData.load();
        return !stack.isEmpty() && CCStaticData.getItemTagManager().matches(SALVAGEABLE_TAG, stack);
    }

    private static void addSplitDrops(LivingDropsEvent event, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        int remaining = stack.getCount();
        while (remaining > 0) {
            ItemStack split = stack.copy();
            int batch = Math.min(remaining, split.getMaxStackSize());
            split.setCount(batch);
            addDrop(event, split);
            remaining -= batch;
        }
    }

    private static void addDrop(LivingDropsEvent event, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ParasiteUtil.onDecayConversion(stack, event.getEntityLiving().world);
        if (CorpseItemUtil.isCorpse(stack)) {
            event.getDrops().add(
                new EntityCorpseDrop(
                    event.getEntityLiving().world,
                    event.getEntityLiving().posX,
                    event.getEntityLiving().posY,
                    event.getEntityLiving().posZ,
                    stack
                )
            );
            return;
        }
        event.getDrops().add(new EntityItem(
            event.getEntityLiving().world,
            event.getEntityLiving().posX,
            event.getEntityLiving().posY,
            event.getEntityLiving().posZ,
            stack
        ));
    }

    private static void applyOutcomeToExistingOrganDrops(LivingDropsEvent event, BiologicalOutcomeContext outcomeContext) {
        if (outcomeContext == null || !outcomeContext.hasRecoveryEffects()) {
            return;
        }
        for (EntityItem entityItem : event.getDrops()) {
            ItemStack stack = entityItem.getItem();
            ItemStack adjusted = CCEnchantmentUtil.applyRecoveryOutcome(
                outcomeContext,
                stack,
                event.getEntityLiving().world,
                event.getEntityLiving().getRNG()
            );
            if (adjusted != stack) {
                entityItem.setItem(adjusted);
            }
        }
    }

    private static void injectBookTable(
        LootTableLoadEvent event,
        ResourceLocation injectedTable,
        String poolName,
        float chance
    ) {
        event.getTable().addPool(
            new LootPool(
                new LootEntry[]{
                    new LootEntryTable(
                        injectedTable,
                        1,
                        0,
                        new LootCondition[]{new RandomChance(chance)},
                        Tags.MOD_ID + ":" + poolName + "_entry"
                    )
                },
                new LootCondition[0],
                new RandomValueRange(1.0F),
                new RandomValueRange(0.0F),
                Tags.MOD_ID + ":" + poolName
            )
        );
    }
}
