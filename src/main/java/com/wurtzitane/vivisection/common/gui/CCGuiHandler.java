package com.wurtzitane.vivisection.common.gui;

import com.wurtzitane.vivisection.client.gui.GuiDissectingTable;
import com.wurtzitane.vivisection.common.corpse.TileEntityDissectingTable;
import com.wurtzitane.vivisection.common.inventory.DissectingTableContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public final class CCGuiHandler implements IGuiHandler {

    public static final CCGuiHandler INSTANCE = new CCGuiHandler();
    public static final int DISSECTING_TABLE_GUI = 1;

    private CCGuiHandler() {
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != DISSECTING_TABLE_GUI) {
            return null;
        }
        TileEntity tileEntity = world.getTileEntity(new BlockPos(x, y, z));
        return tileEntity instanceof TileEntityDissectingTable
            ? new DissectingTableContainer(player.inventory, (TileEntityDissectingTable) tileEntity)
            : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != DISSECTING_TABLE_GUI) {
            return null;
        }
        TileEntity tileEntity = world.getTileEntity(new BlockPos(x, y, z));
        return tileEntity instanceof TileEntityDissectingTable
            ? new GuiDissectingTable(new DissectingTableContainer(player.inventory, (TileEntityDissectingTable) tileEntity))
            : null;
    }
}
