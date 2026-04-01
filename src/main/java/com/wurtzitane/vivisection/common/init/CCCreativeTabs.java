package com.wurtzitane.vivisection.common.init;

import com.wurtzitane.vivisection.Tags;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public final class CCCreativeTabs {

    public static final CreativeTabs ORGANS = new CreativeTabs(Tags.MOD_ID + ".organs") {
        @Override
        public ItemStack createIcon() {
            return CCItems.HUMAN_STOMACH == null ? new ItemStack(Items.APPLE) : new ItemStack(CCItems.HUMAN_STOMACH);
        }
    };

    private CCCreativeTabs() {
    }
}
