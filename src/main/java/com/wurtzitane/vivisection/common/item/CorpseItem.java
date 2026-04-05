package com.wurtzitane.vivisection.common.item;

import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.corpse.CorpseItemUtil;
import com.wurtzitane.vivisection.common.corpse.CorpseSnapshot;
import com.wurtzitane.vivisection.common.entity.EntityCorpseDrop;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public final class CorpseItem extends CCBaseItem {

    public CorpseItem() {
        super(1);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        CorpseSnapshot snapshot = CorpseItemUtil.getSnapshot(stack);
        if (snapshot == null || snapshot.getDisplayName().isEmpty()) {
            return super.getItemStackDisplayName(stack);
        }
        return I18n.translateToLocalFormatted("item.vivisection.corpse.named", snapshot.getDisplayName());
    }

    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return CCConfig.INSTANCE.ENABLE_CORPSE_EXPANSION
            && CCConfig.INSTANCE.ENABLE_CORPSE_RENDERING
            && CorpseItemUtil.isCorpse(stack);
    }

    @Override
    public Entity createEntity(World world, Entity location, ItemStack itemstack) {
        EntityCorpseDrop corpseDrop = new EntityCorpseDrop(world, location.posX, location.posY, location.posZ, itemstack.copy());
        corpseDrop.motionX = location.motionX;
        corpseDrop.motionY = location.motionY;
        corpseDrop.motionZ = location.motionZ;
        corpseDrop.setPickupDelay(10);
        return corpseDrop;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        CorpseSnapshot snapshot = CorpseItemUtil.getSnapshot(stack);
        if (snapshot == null) {
            tooltip.add(TextFormatting.DARK_RED + I18n.translateToLocal("tooltip.vivisection.corpse.invalid"));
            return;
        }
        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("tooltip.vivisection.corpse.entity", snapshot.getDisplayName()));
        if (snapshot.getDeathCause() != null) {
            tooltip.add(TextFormatting.DARK_GRAY + I18n.translateToLocalFormatted("tooltip.vivisection.corpse.cause", snapshot.getDeathCause()));
        }
        if (CorpseItemUtil.hasAnyClaims(stack)) {
            tooltip.add(TextFormatting.YELLOW + I18n.translateToLocal("tooltip.vivisection.corpse.partial"));
        } else {
            tooltip.add(TextFormatting.DARK_GRAY + I18n.translateToLocal("tooltip.vivisection.corpse.fresh"));
        }
    }
}
