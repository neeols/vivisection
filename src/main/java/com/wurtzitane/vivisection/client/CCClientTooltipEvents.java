package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.data.OrganPowerDefinition;
import com.wurtzitane.vivisection.common.data.OrganData;
import com.wurtzitane.vivisection.common.data.OrganManager;
import com.wurtzitane.vivisection.common.data.OrganPowerManager;
import com.wurtzitane.vivisection.common.init.CCEnchantments;
import com.wurtzitane.vivisection.common.parasite.ParasiteUtil;
import com.wurtzitane.vivisection.common.preservation.FreshnessBand;
import com.wurtzitane.vivisection.common.preservation.PreservationReconciler;
import com.wurtzitane.vivisection.common.preservation.PreservationState;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class CCClientTooltipEvents {

    private static final DecimalFormat SCORE_FORMAT =
        new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.US));

    private CCClientTooltipEvents() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }

        appendOrganScores(event, stack);
        appendOrganPowers(event, stack);
        appendOrganIdentity(event, stack);
        appendParasites(event, stack);
        appendPreservation(event, stack);
        appendCompatibility(event, stack);
    }

    private static void appendOrganScores(ItemTooltipEvent event, ItemStack stack) {
        OrganData organData = OrganManager.getEntry(stack);
        if (organData == null || organData.organScores.isEmpty()) {
            return;
        }

        event.getToolTip().add(TextFormatting.DARK_RED + I18n.format("tooltip.vivisection.organ_scores"));
        for (Map.Entry<ResourceLocation, Float> entry : organData.organScores.entrySet()) {
            TextFormatting color = entry.getValue().floatValue() < 0.0F ? TextFormatting.RED : TextFormatting.GRAY;
            event.getToolTip().add(
                color + prettify(entry.getKey()) + ": " + SCORE_FORMAT.format(entry.getValue().floatValue())
            );
        }
    }

    private static void appendOrganPowers(ItemTooltipEvent event, ItemStack stack) {
        OrganData organData = OrganManager.getEntry(stack);
        if (organData == null || organData.powers.isEmpty()) {
            return;
        }

        event.getToolTip().add(TextFormatting.DARK_AQUA + I18n.format("tooltip.vivisection.organ_powers"));
        for (Map.Entry<ResourceLocation, Float> entry : organData.powers.entrySet()) {
            OrganPowerDefinition definition = OrganPowerManager.get(entry.getKey());
            float displayValue = definition == null
                ? entry.getValue().floatValue()
                : entry.getValue().floatValue() * definition.getDisplayScale();
            event.getToolTip().add(
                TextFormatting.AQUA + powerName(entry.getKey()) + ": " + SCORE_FORMAT.format(displayValue)
            );

            String hintKey = "tooltip.vivisection.power_hint." + entry.getKey().getPath();
            if (I18n.hasKey(hintKey)) {
                event.getToolTip().add(TextFormatting.DARK_GRAY + I18n.format(hintKey));
            }
        }
    }

    private static void appendOrganIdentity(ItemTooltipEvent event, ItemStack stack) {
        OrganData organData = OrganManager.getEntry(stack);
        if (organData == null) {
            return;
        }

        if (organData.artificial) {
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("tooltip.vivisection.identity.artificial"));
        } else if (organData.pseudoOrgan) {
            event.getToolTip().add(TextFormatting.DARK_GRAY + I18n.format("tooltip.vivisection.identity.pseudo"));
        }
        if (organData.hasOrganTag(new ResourceLocation("chestcavity", "aquatic"))) {
            event.getToolTip().add(TextFormatting.AQUA + I18n.format("tooltip.vivisection.identity.aquatic"));
        }
        if (organData.hasOrganTag(new ResourceLocation("chestcavity", "guardian"))) {
            event.getToolTip().add(TextFormatting.BLUE + I18n.format("tooltip.vivisection.identity.guardian"));
        }
        if (organData.hasOrganTag(new ResourceLocation("chestcavity", "cephalopod"))) {
            event.getToolTip().add(TextFormatting.DARK_AQUA + I18n.format("tooltip.vivisection.identity.cephalopod"));
        }
        event.getToolTip().add(
            (organData.parasiteHost ? TextFormatting.DARK_GREEN : TextFormatting.DARK_GRAY)
                + I18n.format(
                    organData.parasiteHost
                        ? "tooltip.vivisection.parasites.hostable"
                        : "tooltip.vivisection.parasites.non_hostable"
                )
        );
    }

    private static void appendParasites(ItemTooltipEvent event, ItemStack stack) {
        java.util.List<ResourceLocation> parasites = ParasiteUtil.getParasites(stack);
        if (parasites.isEmpty()) {
            return;
        }
        event.getToolTip().add(TextFormatting.DARK_GREEN + I18n.format("tooltip.vivisection.parasites.title"));
        for (ResourceLocation parasiteId : parasites) {
            event.getToolTip().add(TextFormatting.GREEN + prettify(parasiteId));
        }
    }

    private static void appendCompatibility(ItemTooltipEvent event, ItemStack stack) {
        if (!OrganManager.hasEntry(stack)
            && EnchantmentHelper.getEnchantmentLevel(CCEnchantments.MALPRACTICE, stack) <= 0
            && EnchantmentHelper.getEnchantmentLevel(CCEnchantments.O_NEGATIVE, stack) <= 0
            && !hasCompatibilityTag(stack)) {
            return;
        }

        EntityPlayer player = event.getEntityPlayer();
        if (player == null) {
            return;
        }

        if (EnchantmentHelper.getEnchantmentLevel(CCEnchantments.MALPRACTICE, stack) > 0) {
            event.getToolTip().add(TextFormatting.RED + I18n.format("tooltip.vivisection.compat.unsafe"));
            return;
        }

        NBTTagCompound compatibilityTag = getCompatibilityTag(stack);
        if (compatibilityTag == null) {
            event.getToolTip().add(TextFormatting.GREEN + I18n.format("tooltip.vivisection.compat.safe"));
            return;
        }

        int compatibilityLevel =
            ChestCavityUtil.getCompatibilityLevel(ChestCavityEntityAccess.getOrCreate(player), stack);
        if (compatibilityLevel > 0) {
            event.getToolTip().add(TextFormatting.GREEN + I18n.format("tooltip.vivisection.compat.safe"));
            return;
        }

        String ownerName = compatibilityTag.getString("name");
        if (ownerName == null || ownerName.isEmpty()) {
            ownerName = "Unknown";
        }
        event.getToolTip().add(
            TextFormatting.RED + I18n.format("tooltip.vivisection.compat.owner", ownerName)
        );
        if (CCConfig.INSTANCE.SHOW_OWNER_WARNINGS) {
            event.getToolTip().add(TextFormatting.DARK_RED + I18n.format("tooltip.vivisection.owner_warning"));
        }
    }

    private static void appendPreservation(ItemTooltipEvent event, ItemStack stack) {
        PreservationState state = PreservationReconciler.getState(stack);
        if (!state.isTracked()) {
            return;
        }
        if (CCConfig.INSTANCE.SHOW_FRESHNESS_TOOLTIPS) {
            event.getToolTip().add(
                TextFormatting.BLUE + I18n.format("tooltip.vivisection.freshness", freshnessName(state.getFreshnessBand()))
            );
        }
        if (state.getProfileId() != null) {
            event.getToolTip().add(
                TextFormatting.DARK_BLUE + I18n.format("tooltip.vivisection.preservation_profile", prettify(state.getProfileId()))
            );
        }
    }

    private static boolean hasCompatibilityTag(ItemStack stack) {
        return getCompatibilityTag(stack) != null;
    }

    private static NBTTagCompound getCompatibilityTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(ChestCavityUtil.COMPATIBILITY_TAG, 10)) {
            return null;
        }
        return tag.getCompoundTag(ChestCavityUtil.COMPATIBILITY_TAG);
    }

    private static String prettify(ResourceLocation scoreId) {
        String path = scoreId.getPath();
        StringBuilder builder = new StringBuilder(path.length());
        boolean uppercase = true;
        for (int i = 0; i < path.length(); i++) {
            char character = path.charAt(i);
            if (character == '_') {
                builder.append(' ');
                uppercase = true;
            } else if (uppercase) {
                builder.append(Character.toUpperCase(character));
                uppercase = false;
            } else {
                builder.append(character);
            }
        }
        return builder.toString();
    }

    private static String powerName(ResourceLocation powerId) {
        String translationKey = "tooltip.vivisection.power." + powerId.getPath();
        return I18n.hasKey(translationKey) ? I18n.format(translationKey) : prettify(powerId);
    }

    private static String freshnessName(FreshnessBand band) {
        switch (band) {
            case FRESH:
                return I18n.format("tooltip.vivisection.freshness.fresh");
            case AGEING:
                return I18n.format("tooltip.vivisection.freshness.ageing");
            case SPOILING:
                return I18n.format("tooltip.vivisection.freshness.spoiling");
            case DECAYED:
                return I18n.format("tooltip.vivisection.freshness.decayed");
            case STABLE:
            default:
                return I18n.format("tooltip.vivisection.freshness.stable");
        }
    }
}
