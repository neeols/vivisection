package com.wurtzitane.vivisection.common.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraft.client.util.ITooltipFlag;

import javax.annotation.Nullable;
import java.util.List;

public final class ItemMedicalStorageBlock extends ItemBlock {

    private final String tooltipKey;

    public ItemMedicalStorageBlock(Block block, String tooltipKey) {
        super(block);
        this.tooltipKey = tooltipKey;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.DARK_GRAY + I18n.translateToLocal(this.tooltipKey));
    }
}
