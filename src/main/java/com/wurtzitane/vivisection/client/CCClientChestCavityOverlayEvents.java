package com.wurtzitane.vivisection.client;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityDisplaySnapshot;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.data.ChestCavityType;
import com.wurtzitane.vivisection.common.data.ChestCavityTypes;
import com.wurtzitane.vivisection.common.init.CCOrganScores;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class CCClientChestCavityOverlayEvents {

    private static final DecimalFormat VALUE_FORMAT =
        new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US));
    private static final ResourceLocation[] IMPORTANT_SCORES = new ResourceLocation[] {
        CCOrganScores.HEALTH,
        CCOrganScores.BREATH_CAPACITY,
        CCOrganScores.BREATH_RECOVERY,
        CCOrganScores.DEFENSE,
        CCOrganScores.STRENGTH,
        CCOrganScores.SPEED,
        CCOrganScores.FILTRATION,
        CCOrganScores.DETOXIFICATION,
        CCOrganScores.INCOMPATIBILITY,
        CCOrganScores.LUCK
    };

    private CCClientChestCavityOverlayEvents() {
    }

    @SubscribeEvent
    public static void onGuiDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.getGui() instanceof GuiChest)) {
            return;
        }

        CCClientChestCavityContext.Context context = CCClientChestCavityContext.getActive();
        if (context == null) {
            return;
        }

        ChestCavityType type = ChestCavityTypes.getType(context.getTypeId());
        if (type == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (!(event.getGui() instanceof GuiContainer) || minecraft.player == null || minecraft.player.openContainer == null) {
            return;
        }

        List<ItemStack> stacks = new ArrayList<ItemStack>();
        List<Slot> slots = minecraft.player.openContainer.inventorySlots;
        for (int i = 0; i < context.getSlotCount() && i < slots.size(); i++) {
            stacks.add(slots.get(i).getStack());
        }

        ChestCavityDisplaySnapshot snapshot =
            ChestCavityUtil.buildDisplaySnapshot(
                type,
                context.getCompatibilityId(),
                stacks,
                context.getSlotCount(),
                context.getEquipmentAugmentId(),
                context.getEffectiveDisplayName(),
                context.hasCustomLabel(),
                context.isChestLocked(),
                context.getLabelAuthorState(),
                context.getLabelAuthorName()
            );
        renderPanel((GuiContainer) event.getGui(), context, snapshot);
    }

    private static void renderPanel(
        GuiContainer gui,
        CCClientChestCavityContext.Context context,
        ChestCavityDisplaySnapshot snapshot
    ) {
        Minecraft minecraft = Minecraft.getMinecraft();
        ScaledResolution scaledResolution = new ScaledResolution(minecraft);
        int width = 132;
        int x = gui.getGuiLeft() + gui.getXSize() + 6;
        if (x + width > scaledResolution.getScaledWidth() - 4) {
            x = Math.max(4, gui.getGuiLeft() - width - 6);
        }
        int y = gui.getGuiTop();

        List<String> lines = new ArrayList<String>();
        lines.add(context.isExtractionMode() ? I18n.format("tooltip.vivisection.live_stats.extraction") : I18n.format("tooltip.vivisection.live_stats.title"));
        lines.add(I18n.format("tooltip.vivisection.live_stats.cavity", snapshot.getEffectiveDisplayName()));
        if (snapshot.isChestLocked()) {
            lines.add(I18n.format("tooltip.vivisection.live_stats.access", I18n.format("tooltip.vivisection.live_stats.access.locked")));
        }
        if (snapshot.getLabelAuthorState() == ChestCavityDisplaySnapshot.LabelAuthorState.REVEALED) {
            lines.add(I18n.format("tooltip.vivisection.live_stats.marked_by", snapshot.getLabelAuthorName()));
        }
        lines.add(I18n.format("tooltip.vivisection.live_stats.capacity", Integer.valueOf(context.getSlotCount()), Integer.valueOf(context.getDormantOverflowCount())));
        if (context.getEquipmentAugmentId() != null) {
            lines.add(I18n.format("tooltip.vivisection.live_stats.augment", prettify(context.getEquipmentAugmentId().getPath())));
        }
        if (context.getResolutionKind().name().startsWith("FALLBACK_")) {
            lines.add(I18n.format("tooltip.vivisection.live_stats.fallback", prettify(context.getResolutionKind().name())));
        } else if (context.getResolutionKind().name().startsWith("UNSUPPORTED")) {
            lines.add(I18n.format("tooltip.vivisection.live_stats.unsupported"));
        }

        for (ResourceLocation scoreId : IMPORTANT_SCORES) {
            Float value = snapshot.getOrganScores().get(scoreId);
            if (value == null || Math.abs(value.floatValue()) < 0.01F) {
                continue;
            }
            lines.add(scoreLabel(scoreId) + ": " + VALUE_FORMAT.format(value.floatValue()));
        }

        for (com.wurtzitane.vivisection.common.chestcavity.ResolvedOrganPower resolvedPower : snapshot.getResolvedPowers()) {
            float displayValue =
                resolvedPower.getValue() * resolvedPower.getDefinition().getDisplayScale();
            lines.add(
                powerLabel(resolvedPower.getDefinition().getId()) + ": " + VALUE_FORMAT.format(displayValue)
            );
        }
        for (ResourceLocation synergyId : snapshot.getActiveSynergies()) {
            lines.add(I18n.format("tooltip.vivisection.live_stats.synergy", prettify(synergyId.getPath())));
        }
        for (String parasiteLine : snapshot.getParasiteSummary()) {
            lines.add(I18n.format("tooltip.vivisection.live_stats.parasites", parasiteLine));
        }

        int maxLines = Math.max(6, (scaledResolution.getScaledHeight() - y - 8) / 10);
        int hiddenLines = Math.max(0, lines.size() - maxLines);
        int displayedLines = Math.min(lines.size(), maxLines);
        int height = 6 + (displayedLines * 10) + (hiddenLines > 0 ? 10 : 0);
        Gui.drawRect(x - 4, y - 4, x + width, y + height, 0xAA100607);
        Gui.drawRect(x - 3, y - 3, x + width - 1, y + height - 1, 0x66311512);

        for (int i = 0; i < displayedLines; i++) {
            int color = i == 0 ? 0xF2E4DB : 0xD1B29F;
            minecraft.fontRenderer.drawStringWithShadow(lines.get(i), x, y + (i * 10), color);
        }
        if (hiddenLines > 0) {
            minecraft.fontRenderer.drawStringWithShadow(
                I18n.format("tooltip.vivisection.live_stats.more", Integer.valueOf(hiddenLines)),
                x,
                y + (displayedLines * 10),
                0xA98D7B
            );
        }
    }

    private static String powerLabel(ResourceLocation powerId) {
        String key = "tooltip.vivisection.power." + powerId.getPath();
        return I18n.hasKey(key) ? I18n.format(key) : prettify(powerId.getPath());
    }

    private static String scoreLabel(ResourceLocation scoreId) {
        String key = "tooltip.vivisection.score." + scoreId.getPath();
        return I18n.hasKey(key) ? I18n.format(key) : prettify(scoreId.getPath());
    }

    private static String prettify(String raw) {
        String lower = raw.toLowerCase(Locale.US);
        StringBuilder builder = new StringBuilder(lower.length());
        boolean capitalize = true;
        for (int i = 0; i < lower.length(); i++) {
            char character = lower.charAt(i);
            if (character == '_' || character == ':') {
                builder.append(' ');
                capitalize = true;
            } else if (capitalize) {
                builder.append(Character.toUpperCase(character));
                capitalize = false;
            } else {
                builder.append(character);
            }
        }
        return builder.toString();
    }
}
