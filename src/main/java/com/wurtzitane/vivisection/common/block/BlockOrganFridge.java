package com.wurtzitane.vivisection.common.block;

import com.wurtzitane.vivisection.common.storage.TileEntityOrganFridge;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class BlockOrganFridge extends BlockMedicalStorage {

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityOrganFridge();
    }
}
