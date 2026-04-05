package com.wurtzitane.vivisection.common.block;

import com.wurtzitane.vivisection.Vivisection;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.corpse.TileEntityDissectingTable;
import com.wurtzitane.vivisection.common.gui.CCGuiHandler;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class BlockDissectingTable extends BlockContainer {

    public BlockDissectingTable() {
        super(Material.WOOD);
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setHarvestLevel("axe", 0);
        this.setSoundType(SoundType.WOOD);
    }

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityDissectingTable();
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
        if (!CCConfig.INSTANCE.ENABLE_CORPSE_EXPANSION || !CCConfig.INSTANCE.ENABLE_CORPSE_PROCESSING || !CCConfig.INSTANCE.ENABLE_DISSECTING_TABLE) {
            playerIn.sendStatusMessage(
                new net.minecraft.util.text.TextComponentTranslation("message.vivisection.dissecting_table.disabled"),
                true
            );
            return true;
        }
        playerIn.openGui(Vivisection.INSTANCE, CCGuiHandler.DISSECTING_TABLE_GUI, worldIn, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        TileEntity tileEntity = worldIn.getTileEntity(pos);
        if (tileEntity instanceof TileEntityDissectingTable) {
            InventoryHelper.dropInventoryItems(worldIn, pos, (TileEntityDissectingTable) tileEntity);
            worldIn.updateComparatorOutputLevel(pos, this);
        }
        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }
}
