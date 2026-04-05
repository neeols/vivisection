package com.wurtzitane.vivisection.client.gui;

import com.wurtzitane.vivisection.client.CCClientChestCavityRenameContext;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.network.CCNetwork;
import com.wurtzitane.vivisection.common.network.ChestCavityRenameCommitMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

public final class GuiChestCavityRename extends GuiContainer {

    private static final int GUI_WIDTH = 232;
    private static final int GUI_HEIGHT = 244;
    private static final int HEADER_HEIGHT = 24;
    private static final int CARD_Y = 28;
    private static final int CARD_WIDTH = 72;
    private static final int CARD_HEIGHT = 56;
    private static final int CURRENT_CARD_X = 12;
    private static final int PREVIEW_CARD_X = GUI_WIDTH - CARD_WIDTH - 12;
    private static final int INPUT_PANEL_X = 12;
    private static final int INPUT_PANEL_Y = 96;
    private static final int INPUT_PANEL_WIDTH = GUI_WIDTH - 24;
    private static final int INPUT_PANEL_HEIGHT = 30;
    private static final int TEXT_FIELD_X = 22;
    private static final int TEXT_FIELD_Y = 109;
    private static final int TEXT_FIELD_WIDTH = GUI_WIDTH - 44;
    private static final int BUTTON_WIDTH = 70;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_X = (GUI_WIDTH - BUTTON_WIDTH) / 2;
    private static final int BUTTON_Y = 136;
    private static final int PLAYER_INVENTORY_LABEL_Y = 150;
    private static final int VALIDATION_Y = 131;

    private static final int COLOR_FRAME = 0xFF1F1B18;
    private static final int COLOR_PARCHMENT_TOP = 0xFFE0D7C9;
    private static final int COLOR_PARCHMENT_BOTTOM = 0xFFC9C0B1;
    private static final int COLOR_HEADER_TOP = 0xFFE9E2D4;
    private static final int COLOR_HEADER_BOTTOM = 0xFFD6CCBD;
    private static final int COLOR_CARD_TOP = 0xFFF1EBE0;
    private static final int COLOR_CARD_BOTTOM = 0xFFD5CCBE;
    private static final int COLOR_FIELD_FILL = 0xFF1D2329;
    private static final int COLOR_FIELD_TEXT = 0xFFF4F2EE;
    private static final int COLOR_FIELD_BORDER = 0xFF4C6270;
    private static final int COLOR_FIELD_BORDER_INVALID = 0xFFA04040;
    private static final int COLOR_PANEL_SHADOW = 0x5533211A;
    private static final int COLOR_TEXT = 0xFF3B342D;
    private static final int COLOR_MUTED_TEXT = 0xFF736A5E;
    private static final int COLOR_ACCENT = 0xFF7A6551;
    private static final int COLOR_ERROR = 0xFFB14343;

    private final CCClientChestCavityRenameContext.Context context;
    private GuiTextField nameField;
    private RenameButton commitButton;
    private ChestCavityUtil.LabelValidationResult validation;
    private boolean commitPending;
    private int lineScrollOffset;

    public GuiChestCavityRename(Container inventorySlotsIn, CCClientChestCavityRenameContext.Context context) {
        super(inventorySlotsIn);
        this.context = context;
        this.xSize = GUI_WIDTH;
        this.ySize = GUI_HEIGHT;
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);

        this.nameField = new GuiTextField(
            0,
            this.fontRenderer,
            this.guiLeft + TEXT_FIELD_X,
            this.guiTop + TEXT_FIELD_Y,
            TEXT_FIELD_WIDTH,
            12
        );
        this.nameField.setCanLoseFocus(false);
        this.nameField.setFocused(true);
        this.nameField.setEnableBackgroundDrawing(false);
        this.nameField.setTextColor(COLOR_FIELD_TEXT);
        this.nameField.setDisabledTextColour(COLOR_FIELD_TEXT);
        this.nameField.setMaxStringLength(128);
        this.nameField.setText(this.context.getInitialRawText());
        this.nameField.setCursorPositionEnd();
        this.nameField.setSelectionPos(0);
        this.lineScrollOffset = 0;

        this.commitButton = new RenameButton(
            0,
            this.guiLeft + BUTTON_X,
            this.guiTop + BUTTON_Y,
            BUTTON_WIDTH,
            BUTTON_HEIGHT,
            ""
        );
        this.buttonList.add(this.commitButton);
        refreshValidation();
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        this.nameField.updateCursorCounter();
        syncTextScroll();
        updatePreviewSlot();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button == this.commitButton && button.enabled && !this.commitPending) {
            this.commitPending = true;
            this.commitButton.enabled = false;
            CCNetwork.CHANNEL.sendToServer(
                new ChestCavityRenameCommitMessage(this.inventorySlots.windowId, this.nameField.getText())
            );
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.nameField.textboxKeyTyped(typedChar, keyCode)) {
            this.commitPending = false;
            refreshValidation();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.nameField.mouseClicked(mouseX, mouseY, mouseButton);
        syncTextScroll();
    }

    @Override
    protected void handleMouseClick(Slot slotIn, int slotId, int mouseButton, ClickType type) {
        if (slotId >= 0 && slotId < 3) {
            return;
        }
        super.handleMouseClick(slotIn, slotId, mouseButton, type);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.nameField.drawTextBox();
        drawInvalidCharacterMarkers();
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        drawCenteredString(
            this.fontRenderer,
            I18n.format("gui.vivisection.chest_cavity_rename.title"),
            this.xSize / 2,
            10,
            COLOR_TEXT
        );

        drawCenteredString(
            this.fontRenderer,
            I18n.format("gui.vivisection.chest_cavity_rename.current"),
            CURRENT_CARD_X + (CARD_WIDTH / 2),
            CARD_Y + 8,
            COLOR_MUTED_TEXT
        );
        drawCenteredString(
            this.fontRenderer,
            I18n.format("gui.vivisection.chest_cavity_rename.preview"),
            PREVIEW_CARD_X + (CARD_WIDTH / 2),
            CARD_Y + 8,
            COLOR_MUTED_TEXT
        );
        drawCenteredString(
            this.fontRenderer,
            I18n.format("gui.vivisection.chest_cavity_rename.flow"),
            this.xSize / 2,
            CARD_Y + 28,
            COLOR_ACCENT
        );

        this.fontRenderer.drawString(
            I18n.format("gui.vivisection.chest_cavity_rename.input"),
            INPUT_PANEL_X + 10,
            INPUT_PANEL_Y - 10,
            COLOR_MUTED_TEXT
        );

        String validationLine = this.validation != null && this.validation.getErrorTranslationKey() != null
            ? I18n.format(this.validation.getErrorTranslationKey())
            : I18n.format("gui.vivisection.chest_cavity_rename.hint");
        int validationColor = this.validation != null && this.validation.getActionKind() == ChestCavityUtil.LabelActionKind.INVALID
            ? COLOR_ERROR
            : COLOR_MUTED_TEXT;
        drawCenteredString(this.fontRenderer, validationLine, this.xSize / 2, VALIDATION_Y, validationColor);

        this.fontRenderer.drawString(
            I18n.format("container.inventory"),
            35,
            PLAYER_INVENTORY_LABEL_Y,
            COLOR_TEXT
        );
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int left = this.guiLeft;
        int top = this.guiTop;

        drawPanel(left, top, this.xSize, this.ySize, COLOR_FRAME, COLOR_PARCHMENT_TOP, COLOR_PARCHMENT_BOTTOM);
        drawPanel(left + 4, top + 4, this.xSize - 8, HEADER_HEIGHT, COLOR_FRAME, COLOR_HEADER_TOP, COLOR_HEADER_BOTTOM);

        drawShadow(left + CURRENT_CARD_X + 2, top + CARD_Y + 3, CARD_WIDTH, CARD_HEIGHT);
        drawShadow(left + PREVIEW_CARD_X + 2, top + CARD_Y + 3, CARD_WIDTH, CARD_HEIGHT);
        drawPanel(left + CURRENT_CARD_X, top + CARD_Y, CARD_WIDTH, CARD_HEIGHT, COLOR_FRAME, COLOR_CARD_TOP, COLOR_CARD_BOTTOM);
        drawPanel(left + PREVIEW_CARD_X, top + CARD_Y, CARD_WIDTH, CARD_HEIGHT, COLOR_FRAME, COLOR_CARD_TOP, COLOR_CARD_BOTTOM);

        drawPanel(
            left + INPUT_PANEL_X,
            top + INPUT_PANEL_Y,
            INPUT_PANEL_WIDTH,
            INPUT_PANEL_HEIGHT,
            COLOR_FRAME,
            COLOR_CARD_TOP,
            COLOR_CARD_BOTTOM
        );

        drawInset(
            left + TEXT_FIELD_X - 5,
            top + TEXT_FIELD_Y - 4,
            TEXT_FIELD_WIDTH + 10,
            20,
            this.validation != null && this.validation.getActionKind() == ChestCavityUtil.LabelActionKind.INVALID
                ? COLOR_FIELD_BORDER_INVALID
                : COLOR_FIELD_BORDER,
            COLOR_FIELD_FILL
        );

        drawInset(left + 38, top + 46, 20, 20, 0xFF5E554B, 0xFFD8CFBF);
        drawInset(left + 174, top + 46, 20, 20, 0xFF5E554B, 0xFFD8CFBF);

        Gui.drawRect(left + 12, top + 144, left + this.xSize - 12, top + 145, 0x5545342B);
        drawPanel(left + 20, top + 43, 4, 26, 0x00000000, 0x55C7B298, 0x338F7F6D);
        drawPanel(left + this.xSize - 24, top + 43, 4, 26, 0x00000000, 0x55C7B298, 0x338F7F6D);
    }

    private void refreshValidation() {
        this.validation = ChestCavityUtil.analyzeLabelInput(
            this.nameField.getText(),
            this.context.getDefaultDisplayName(),
            this.context.hasCustomLabel() ? this.context.getInitialRawText() : null,
            this.context.getCurrentEffectiveDisplayName()
        );
        syncTextScroll();
        updatePreviewSlot();
        this.commitButton.displayString = I18n.format(
            this.validation.clearsLabel()
                ? "gui.vivisection.chest_cavity_rename.button.reset"
                : "gui.vivisection.chest_cavity_rename.button.rename"
        );
        this.commitButton.enabled = !this.commitPending && this.validation.isCommitAllowed();
    }

    private void updatePreviewSlot() {
        if (this.inventorySlots.inventorySlots.size() < 3 || this.validation == null) {
            return;
        }
        ItemStack basePreview = previewBaseStack();
        if (basePreview.isEmpty()) {
            return;
        }
        if (this.validation.getPreviewName().isEmpty()) {
            basePreview.clearCustomName();
        } else {
            basePreview.setStackDisplayName(this.validation.getPreviewName());
        }
        this.inventorySlots.inventorySlots.get(2).putStack(basePreview);
    }

    private ItemStack previewBaseStack() {
        ItemStack currentStack = this.inventorySlots.inventorySlots.get(0).getStack();
        if (!currentStack.isEmpty()) {
            return currentStack.copy();
        }
        ItemStack existingPreview = this.inventorySlots.inventorySlots.get(2).getStack();
        return existingPreview.isEmpty() ? ItemStack.EMPTY : existingPreview.copy();
    }

    private void drawInvalidCharacterMarkers() {
        if (this.validation == null || this.validation.getInvalidCharacterIndices().isEmpty()) {
            return;
        }
        String text = this.nameField.getText();
        if (text.isEmpty()) {
            return;
        }

        String visibleText = visibleText(text);
        int baseX = this.guiLeft + TEXT_FIELD_X;
        int markerY = this.guiTop + TEXT_FIELD_Y + 11;
        for (Integer invalidIndex : this.validation.getInvalidCharacterIndices()) {
            int index = invalidIndex.intValue();
            if (index < this.lineScrollOffset) {
                continue;
            }
            int localIndex = index - this.lineScrollOffset;
            if (localIndex < 0 || localIndex > visibleText.length()) {
                continue;
            }
            int markerX = baseX + this.fontRenderer.getStringWidth(
                visibleText.substring(0, Math.min(localIndex, visibleText.length()))
            );
            if (markerX > this.guiLeft + TEXT_FIELD_X + TEXT_FIELD_WIDTH) {
                continue;
            }
            this.fontRenderer.drawString("^", markerX, markerY, COLOR_ERROR);
        }
    }

    private void syncTextScroll() {
        String text = this.nameField.getText();
        if (this.lineScrollOffset > text.length()) {
            this.lineScrollOffset = text.length();
        }
        int cursorPosition = Math.max(0, Math.min(text.length(), this.nameField.getCursorPosition()));
        if (cursorPosition < this.lineScrollOffset) {
            this.lineScrollOffset = cursorPosition;
        }
        while (this.lineScrollOffset < text.length()) {
            String visibleText = visibleText(text);
            if (cursorPosition <= this.lineScrollOffset + visibleText.length()) {
                break;
            }
            this.lineScrollOffset++;
        }
    }

    private String visibleText(String text) {
        if (this.lineScrollOffset < 0) {
            this.lineScrollOffset = 0;
        }
        if (this.lineScrollOffset > text.length()) {
            this.lineScrollOffset = text.length();
        }
        return this.fontRenderer.trimStringToWidth(text.substring(this.lineScrollOffset), TEXT_FIELD_WIDTH);
    }

    private void drawPanel(int x, int y, int width, int height, int border, int fillTop, int fillBottom) {
        if (border != 0) {
            Gui.drawRect(x, y, x + width, y + height, border);
            drawGradientRect(x + 1, y + 1, x + width - 1, y + height - 1, fillTop, fillBottom);
            return;
        }
        drawGradientRect(x, y, x + width, y + height, fillTop, fillBottom);
    }

    private void drawInset(int x, int y, int width, int height, int border, int fill) {
        Gui.drawRect(x, y, x + width, y + height, border);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + height - 1, fill);
    }

    private void drawShadow(int x, int y, int width, int height) {
        Gui.drawRect(x, y, x + width, y + height, COLOR_PANEL_SHADOW);
    }

    private static final class RenameButton extends GuiButton {

        private RenameButton(int buttonId, int x, int y, int widthIn, int heightIn, String buttonText) {
            super(buttonId, x, y, widthIn, heightIn, buttonText);
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            if (!this.visible) {
                return;
            }

            this.hovered = mouseX >= this.x
                && mouseY >= this.y
                && mouseX < this.x + this.width
                && mouseY < this.y + this.height;

            int borderColor = !this.enabled
                ? 0xFF6E665D
                : this.hovered ? 0xFF5D7C92 : 0xFF5B544B;
            int fillTop = !this.enabled
                ? 0xFF9A9388
                : this.hovered ? 0xFF7E9BAE : 0xFF70685E;
            int fillBottom = !this.enabled
                ? 0xFF7D766D
                : this.hovered ? 0xFF5B7382 : 0xFF4E4841;
            int textColor = !this.enabled ? 0xFFDDD7CE : 0xFFF7F4EF;

            Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, borderColor);
            this.drawGradientRect(this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, fillTop, fillBottom);
            this.drawCenteredString(mc.fontRenderer, this.displayString, this.x + (this.width / 2), this.y + 6, textColor);
        }
    }
}
