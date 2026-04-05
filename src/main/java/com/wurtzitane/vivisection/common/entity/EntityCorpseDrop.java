package com.wurtzitane.vivisection.common.entity;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityCorpseDrop extends EntityItem {

    public EntityCorpseDrop(World worldIn) {
        super(worldIn);
        this.setNoDespawn();
    }

    public EntityCorpseDrop(World worldIn, double x, double y, double z, ItemStack stack) {
        super(worldIn, x, y, z, stack);
        this.setNoDespawn();
    }
}
