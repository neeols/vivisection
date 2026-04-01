package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.init.CCEnchantments;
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
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.conditions.RandomChance;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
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
    private static final ResourceLocation BUTCHERING_TOOL_TAG = new ResourceLocation("chestcavity", "butchering_tool");
    private static final ResourceLocation SALVAGEABLE_TAG = new ResourceLocation("chestcavity", "salvageable");

    private static List<SalvageRecipe> salvageRecipes;

    private CCLootEvents() {
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }

        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(event.getEntityLiving());

        EntityLivingBase killer = resolveKiller(event.getSource());
        if (killer instanceof EntityPlayer && !chestCavity.isOpened()) {
            addGeneratedOrganLoot(event, chestCavity, killer);
        }
        if (killer != null) {
            if (isButcheringTool(killer.getHeldItemMainhand())) {
                salvageDrops(event);
            }
            applyMalpractice(event, killer.getHeldItemMainhand());
        }
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (!DESERT_PYRAMID_LOOT.equals(event.getName())) {
            return;
        }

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

    private static void addGeneratedOrganLoot(
        LivingDropsEvent event,
        ChestCavityInstance chestCavity,
        EntityLivingBase killer
    ) {
        if (EnchantmentHelper.getMaxEnchantmentLevel(CCEnchantments.TOMOPHOBIA, killer) > 0) {
            return;
        }

        int lootingLevel = EnchantmentHelper.getLootingModifier(killer);
        lootingLevel += EnchantmentHelper.getMaxEnchantmentLevel(CCEnchantments.SURGICAL, killer) * 2;
        if (isButcheringTool(killer.getHeldItemMainhand())) {
            lootingLevel = 10 + (10 * lootingLevel);
        }

        for (ItemStack lootStack : chestCavity.getChestCavityType().generateLootDrops(event.getEntityLiving().getRNG(), lootingLevel)) {
            addDrop(event, lootStack);
        }
    }

    private static void salvageDrops(LivingDropsEvent event) {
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
            addSplitDrops(event, output);
        }
    }

    private static void applyMalpractice(LivingDropsEvent event, ItemStack weapon) {
        if (EnchantmentHelper.getEnchantmentLevel(CCEnchantments.MALPRACTICE, weapon) <= 0) {
            return;
        }
        for (EntityItem entityItem : event.getDrops()) {
            ItemStack stack = entityItem.getItem();
            if (OrganManager.isTrueOrgan(stack)) {
                stack.addEnchantment(CCEnchantments.MALPRACTICE, 1);
            }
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
        event.getDrops().add(
            new EntityItem(
                event.getEntityLiving().world,
                event.getEntityLiving().posX,
                event.getEntityLiving().posY,
                event.getEntityLiving().posZ,
                stack
            )
        );
    }
}
