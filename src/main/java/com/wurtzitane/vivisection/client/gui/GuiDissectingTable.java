package com.wurtzitane.vivisection.client.gui;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.client.render.CCCorpseRenderUtil;
import com.wurtzitane.vivisection.common.corpse.CorpseSnapshot;
import com.wurtzitane.vivisection.common.inventory.DissectingTableContainer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

public final class GuiDissectingTable extends GuiContainer {

    private static final ResourceLocation TEXTURE =
        new ResourceLocation(Tags.MOD_ID, "textures/gui/dissecting_table.png");

    private float previewYaw = 180.0F;
    private float previewPitch = 25.0F;
    private boolean draggingPreview;
    private int lastMouseX;
    private int lastMouseY;

    public GuiDissectingTable(DissectingTableContainer inventorySlotsIn) {
        super(inventorySlotsIn);
        this.xSize = 320;
        this.ySize = 246;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(
            net.minecraft.util.text.translation.I18n.translateToLocal("container.vivisection.dissecting_table"),
            148,
            8,
            0x404040
        );
        this.fontRenderer.drawString(this.mc.player.inventory.getDisplayName().getUnformattedText(), 8, this.ySize - 94, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int left = this.guiLeft;
        int top = this.guiTop;
        drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);
        drawRect(left + 34, top + 18, left + 132, top + 116, 0xFF000000);
        drawRect(left + 35, top + 19, left + 131, top + 115, 0xFF101010);
        CorpseSnapshot snapshot = ((DissectingTableContainer) this.inventorySlots).getTable().getCorpseSnapshot();
        if (snapshot != null) {
            CCCorpseRenderUtil.drawCorpsePreview(
                snapshot,
                left + 84,
                top + 104,
                36,
                previewYaw,
                previewPitch
            );
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (clickedMouseButton == 0 && isInsidePreview(mouseX, mouseY)) {
            if (!draggingPreview) {
                draggingPreview = true;
                lastMouseX = mouseX;
                lastMouseY = mouseY;
            } else {
                previewYaw += (mouseX - lastMouseX);
                previewPitch = Math.max(-80.0F, Math.min(80.0F, previewPitch + (mouseY - lastMouseY) * 0.5F));
                lastMouseX = mouseX;
                lastMouseY = mouseY;
            }
        } else {
            draggingPreview = false;
            super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        draggingPreview = false;
        super.mouseReleased(mouseX, mouseY, state);
    }

    private boolean isInsidePreview(int mouseX, int mouseY) {
        int left = this.guiLeft + 34;
        int top = this.guiTop + 18;
        return mouseX >= left && mouseX < left + 98 && mouseY >= top && mouseY < top + 98;
    }
}
