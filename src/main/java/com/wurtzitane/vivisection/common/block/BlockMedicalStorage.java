package com.wurtzitane.vivisection.common.block;

import com.wurtzitane.vivisection.common.advancement.CCAdvancements;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.storage.TileEntityMedicalStorage;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockMedicalStorage extends BlockContainer {

    protected BlockMedicalStorage() {
        super(Material.IRON);
        this.setHardness(2.5F);
        this.setResistance(8.0F);
        this.setHarvestLevel("pickaxe", 0);
        this.setSoundType(SoundType.METAL);
    }

    @Override
    public boolean onBlockActivated(
        World worldIn,
        BlockPos pos,
        IBlockState state,
        EntityPlayer playerIn,
        EnumHand hand,
        EnumFacing facing,
        float hitX,
        float hitY,
        float hitZ
    ) {
        if (worldIn.isRemote) {
            return true;
        }
        TileEntity tileEntity = worldIn.getTileEntity(pos);
        if (tileEntity instanceof TileEntityMedicalStorage) {
            TileEntityMedicalStorage storage = (TileEntityMedicalStorage) tileEntity;
            CCAdvancements.onStorageAccess(playerIn, storage.getMedicalStorageTier(), storage);
            playerIn.displayGUIChest(storage);
            return true;
        }
        return false;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        TileEntity tileEntity = worldIn.getTileEntity(pos);
        if (!worldIn.isRemote && tileEntity instanceof TileEntityMedicalStorage) {
            TileEntityMedicalStorage storage = (TileEntityMedicalStorage) tileEntity;
            if (CCConfig.INSTANCE.PRESERVE_STORAGE_CONTENTS_ON_BREAK) {
                ItemStack drop = new ItemStack(this);
                NBTTagCompound blockEntityTag = storage.writeToNBT(new NBTTagCompound());
                blockEntityTag.removeTag("x");
                blockEntityTag.removeTag("y");
                blockEntityTag.removeTag("z");
                blockEntityTag.removeTag("id");
                drop.setTagInfo("BlockEntityTag", blockEntityTag);
                if (storage.hasCustomName()) {
                    drop.setStackDisplayName(storage.getName());
                }
                spawnAsEntity(worldIn, pos, drop);
            } else {
                net.minecraft.inventory.InventoryHelper.dropInventoryItems(worldIn, pos, storage);
            }
            worldIn.updateComparatorOutputLevel(pos, this);
        }
        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        if (CCConfig.INSTANCE.PRESERVE_STORAGE_CONTENTS_ON_BREAK) {
            return;
        }
        super.getDrops(drops, world, pos, state, fortune);
    }
}
