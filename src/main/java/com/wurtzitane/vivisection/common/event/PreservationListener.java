package com.wurtzitane.vivisection.common.event;

import com.wurtzitane.vivisection.common.preservation.MedicalStorageTier;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface PreservationListener {

    ItemStack onReconcile(ItemStack originalStack, ItemStack reconciledStack, World world, MedicalStorageTier storageTier);
}
