package com.wurtzitane.vivisection.common.block;

import com.wurtzitane.vivisection.common.storage.TileEntityOrganFreezer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class BlockOrganFreezer extends BlockMedicalStorage {

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityOrganFreezer();
    }
}
