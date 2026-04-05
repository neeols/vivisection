package com.wurtzitane.vivisection.client.render;

import com.mojang.authlib.GameProfile;
import com.wurtzitane.vivisection.common.corpse.CorpseDefinition;
import com.wurtzitane.vivisection.common.corpse.CorpseDefinitionManager;
import com.wurtzitane.vivisection.common.corpse.CorpseItemUtil;
import com.wurtzitane.vivisection.common.corpse.CorpseRenderMode;
import com.wurtzitane.vivisection.common.corpse.CorpseSnapshot;
import com.wurtzitane.vivisection.common.init.CCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public final class CCCorpseRenderUtil {

    private CCCorpseRenderUtil() {
    }

    @Nullable
    public static EntityLivingBase createPreviewEntity(CorpseSnapshot snapshot) {
        Minecraft minecraft = Minecraft.getMinecraft();
        World world = minecraft.world;
        if (snapshot == null || world == null) {
            return null;
        }
        try {
            if ("minecraft:player".equals(snapshot.getEntityId().toString()) && snapshot.getGameProfileTag() != null) {
                GameProfile profile = NBTUtil.readGameProfileFromNBT(snapshot.getGameProfileTag());
                if (profile == null) {
                    return null;
                }
                EntityOtherPlayerMP preview = new EntityOtherPlayerMP(minecraft.world, profile);
                preview.readFromNBT(snapshot.getEntityData());
                preview.setHealth(Math.max(1.0F, preview.getHealth()));
                return preview;
            }
            Entity entity = EntityList.createEntityByIDFromName(snapshot.getEntityId(), world);
            if (!(entity instanceof EntityLivingBase)) {
                return null;
            }
            EntityLivingBase living = (EntityLivingBase) entity;
            living.readFromNBT(snapshot.getEntityData());
            living.setHealth(Math.max(1.0F, living.getHealth()));
            return living;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    public static void drawCorpsePreview(CorpseSnapshot snapshot, int x, int y, int scale, float yaw, float pitch) {
        EntityLivingBase preview = shouldRenderEntity(snapshot) ? createPreviewEntity(snapshot) : null;
        if (preview != null) {
            drawEntity(preview, x, y, scale, yaw, pitch);
            return;
        }
        drawFallbackItem(x - 8, y - 8, new ItemStack(CCItems.CORPSE));
    }

    public static void renderWorldCorpse(CorpseSnapshot snapshot, float partialTicks, float yaw, float pitch) {
        EntityLivingBase preview = shouldRenderEntity(snapshot) ? createPreviewEntity(snapshot) : null;
        if (preview != null) {
            RenderManager manager = Minecraft.getMinecraft().getRenderManager();
            GlStateManager.pushMatrix();
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            preview.rotationYaw = yaw;
            preview.rotationPitch = pitch;
            preview.rotationYawHead = yaw;
            preview.prevRotationYawHead = yaw;
            preview.renderYawOffset = yaw;
            manager.renderEntity(preview, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks, false);
            GlStateManager.popMatrix();
            return;
        }

        RenderItem renderItem = Minecraft.getMinecraft().getRenderItem();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.pushMatrix();
        GlStateManager.scale(2.0F, 2.0F, 2.0F);
        renderItem.renderItem(new ItemStack(CCItems.CORPSE), ItemCameraTransforms.TransformType.GROUND);
        GlStateManager.popMatrix();
        RenderHelper.disableStandardItemLighting();
    }

    public static void renderWorldFallbackItem() {
        RenderItem renderItem = Minecraft.getMinecraft().getRenderItem();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.pushMatrix();
        GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.scale(2.0F, 2.0F, 2.0F);
        renderItem.renderItem(new ItemStack(CCItems.CORPSE), ItemCameraTransforms.TransformType.GROUND);
        GlStateManager.popMatrix();
        RenderHelper.disableStandardItemLighting();
    }

    private static void drawEntity(EntityLivingBase entity, int x, int y, int scale, float yaw, float pitch) {
        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, 50.0F);
        GlStateManager.scale((float) (-scale), (float) scale, (float) scale);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
        RenderHelper.enableStandardItemLighting();
        entity.rotationYaw = yaw;
        entity.rotationPitch = pitch;
        entity.rotationYawHead = yaw;
        entity.prevRotationYawHead = yaw;
        entity.renderYawOffset = yaw;
        RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
        renderManager.setPlayerViewY(180.0F);
        renderManager.setRenderShadow(false);
        renderManager.renderEntity(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, false);
        renderManager.setRenderShadow(true);
        GlStateManager.popMatrix();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.setActiveTexture(net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
    }

    private static void drawFallbackItem(int x, int y, ItemStack stack) {
        RenderHelper.enableGUIStandardItemLighting();
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
        RenderHelper.disableStandardItemLighting();
    }

    private static boolean shouldRenderEntity(CorpseSnapshot snapshot) {
        if (snapshot == null) {
            return false;
        }
        CorpseDefinition definition = CorpseDefinitionManager.get(snapshot.getDefinitionId());
        return definition == null || definition.getRenderMode() == CorpseRenderMode.ENTITY;
    }
}
