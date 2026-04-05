package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.data.CCStaticData;
import com.wurtzitane.vivisection.common.food.IFoodStatsAccess;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import com.wurtzitane.vivisection.common.item.CCFoodDefinition;
import com.wurtzitane.vivisection.common.item.CCFoodEffect;
import com.wurtzitane.vivisection.common.item.CCFoodItem;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.util.CCPotionUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CCFoodHooks {

    private static final ResourceLocation ROTTEN_FOOD = new ResourceLocation("chestcavity", "rotten_food");
    private static final ResourceLocation RAW_FISH = new ResourceLocation("chestcavity", "raw_fish");
    private static final ResourceLocation RAW_MEAT = new ResourceLocation("chestcavity", "raw_meat");
    private static final Map<UUID, HungerSnapshot> HUNGER_SNAPSHOTS = new ConcurrentHashMap<UUID, HungerSnapshot>();

    private CCFoodHooks() {
    }

    @SubscribeEvent
    public static void onFoodUseStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntityLiving().world.isRemote
            || !(event.getEntityLiving() instanceof EntityPlayer)
            || !(event.getItem().getItem() instanceof ItemFood)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        HUNGER_SNAPSHOTS.put(player.getUniqueID(), HungerSnapshot.of(player.getActivePotionEffect(MobEffects.HUNGER)));
    }

    @SubscribeEvent
    public static void onFoodUseStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            HUNGER_SNAPSHOTS.remove(event.getEntityLiving().getUniqueID());
        }
    }

    @SubscribeEvent
    public static void onFoodUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        try {
            if (player.world.isRemote || !(event.getItem().getItem() instanceof ItemFood)) {
                return;
            }

            ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(player);

            ItemStack consumedStack = event.getItem();
            ItemFood foodItem = (ItemFood) consumedStack.getItem();
            applyFoodStats(player, chestCavity, consumedStack, foodItem);
            applyDefinedFoodEffects(player, chestCavity, consumedStack);
            restoreRottenFoodHunger(player, chestCavity, consumedStack);
            ParasiteUtil.onNutritionConsumed(player, chestCavity, consumedStack);
            if (tryParasiteInfection(player, chestCavity, consumedStack)) {
                chestCavity.refreshOrganScores();
            }
        } finally {
            HUNGER_SNAPSHOTS.remove(player.getUniqueID());
        }
    }

    private static void applyFoodStats(
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        ItemStack consumedStack,
        ItemFood foodItem
    ) {
        EffectiveFoodScores scores = new EffectiveFoodScores(
            chestCavity.getOrganScore(CCOrganScores.DIGESTION),
            chestCavity.getOrganScore(CCOrganScores.NUTRITION)
        );
        scores = CCOrganFoodCallbacks.dispatch(consumedStack, foodItem, player, chestCavity, scores);

        int baseHunger = foodItem.getHealAmount(consumedStack);
        float baseSaturationModifier = foodItem.getSaturationModifier(consumedStack);
        int effectiveHunger = ChestCavityUtil.applyDigestion(chestCavity, scores.getDigestion(), baseHunger);
        float effectiveSaturationGain = effectiveHunger <= 0
            ? 0.0F
            : ChestCavityUtil.applyNutrition(chestCavity, scores.getNutrition(), baseSaturationModifier) * baseHunger * 2.0F;
        float baseSaturationGain = baseHunger * baseSaturationModifier * 2.0F;

        if (!(player.getFoodStats() instanceof IFoodStatsAccess)) {
            return;
        }
        IFoodStatsAccess foodStats = (IFoodStatsAccess) player.getFoodStats();
        int foodLevel = MathHelper.clamp(
            foodStats.vivisection$getFoodLevel() + (effectiveHunger - baseHunger),
            0,
            20
        );
        foodStats.vivisection$setFoodLevel(foodLevel);
        foodStats.vivisection$setSaturationLevel(
            MathHelper.clamp(
                foodStats.vivisection$getSaturationLevel() + (effectiveSaturationGain - baseSaturationGain),
                0.0F,
                (float) foodLevel
            )
        );
    }

    private static void applyDefinedFoodEffects(
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        ItemStack consumedStack
    ) {
        if (!(consumedStack.getItem() instanceof CCFoodItem)) {
            return;
        }

        CCFoodDefinition definition = ((CCFoodItem) consumedStack.getItem()).getFoodDefinition();
        List<PotionEffect> effects = new ArrayList<PotionEffect>();
        String sourceDescription = consumedStack.getItem().getRegistryName() == null
            ? consumedStack.getItem().getTranslationKey()
            : consumedStack.getItem().getRegistryName().toString();

        for (CCFoodEffect foodEffect : definition.getEffects()) {
            if (player.getRNG().nextFloat() >= foodEffect.getChance()) {
                continue;
            }

            Potion potion = CCPotionUtil.resolvePotion(foodEffect.getPotionId(), sourceDescription);
            if (potion == null) {
                continue;
            }

            effects.add(new PotionEffect(potion, foodEffect.getDuration(), foodEffect.getAmplifier()));
        }

        effects = CCOrganFoodEffectCallbacks.dispatch(effects, consumedStack, player.world, player, chestCavity);
        for (PotionEffect effect : effects) {
            player.addPotionEffect(effect);
        }
    }

    private static void restoreRottenFoodHunger(
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        ItemStack consumedStack
    ) {
        float rotten = chestCavity.getOrganScore(CCOrganScores.ROTGUT) + chestCavity.getOrganScore(CCOrganScores.ROT_DIGESTION);
        if (rotten <= 0.0F || !CCStaticData.getItemTagManager().matches(ROTTEN_FOOD, consumedStack)) {
            return;
        }

        HungerSnapshot snapshot = HUNGER_SNAPSHOTS.get(player.getUniqueID());
        PotionEffect current = player.getActivePotionEffect(MobEffects.HUNGER);
        if (current == null) {
            return;
        }

        player.removePotionEffect(MobEffects.HUNGER);
        if (snapshot != null && snapshot.hunger != null) {
            player.addPotionEffect(new PotionEffect(snapshot.hunger));
        }
    }

    private static boolean tryParasiteInfection(
        EntityPlayer player,
        ChestCavityInstance chestCavity,
        ItemStack consumedStack
    ) {
        CCStaticData.load();
        if (CCStaticData.getItemTagManager().matches(ROTTEN_FOOD, consumedStack)) {
            return ParasiteUtil.infectFromSource(chestCavity, consumedStack, 0.85F);
        }
        if (CCStaticData.getItemTagManager().matches(RAW_FISH, consumedStack)) {
            return ParasiteUtil.infectFromSource(chestCavity, consumedStack, 0.45F);
        }
        if (CCStaticData.getItemTagManager().matches(RAW_MEAT, consumedStack)) {
            return ParasiteUtil.infectFromSource(chestCavity, consumedStack, 0.25F);
        }
        return false;
    }

    private static final class HungerSnapshot {

        private final PotionEffect hunger;

        private HungerSnapshot(PotionEffect hunger) {
            this.hunger = hunger;
        }

        private static HungerSnapshot of(PotionEffect hunger) {
            return new HungerSnapshot(hunger == null ? null : new PotionEffect(hunger));
        }
    }
}
