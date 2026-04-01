package com.wurtzitane.vivisection.common.item;

import com.google.common.collect.Multimap;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public final class ChestAugmentItem extends ItemArmor {

    private final String tooltipKey;

    public ChestAugmentItem(String tooltipKey) {
        super(ArmorMaterial.LEATHER, 0, EntityEquipmentSlot.CHEST);
        this.tooltipKey = tooltipKey;
        CCItemInitUtil.applyMaxDamage(this, 0);
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> modifiers = super.getItemAttributeModifiers(equipmentSlot);
        if (equipmentSlot == this.armorType) {
            modifiers.removeAll(SharedMonsterAttributes.ARMOR.getName());
            modifiers.removeAll(SharedMonsterAttributes.ARMOR_TOUGHNESS.getName());
        }
        return modifiers;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.GRAY + I18n.format(this.tooltipKey));
    }
}
