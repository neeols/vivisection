package com.wurtzitane.vivisection.common.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSword;

public class CCCleaverItem extends ItemSword {

    public CCCleaverItem(Item.ToolMaterial material) {
        super(material);
        this.setCreativeTab(CreativeTabs.COMBAT);
    }
}
