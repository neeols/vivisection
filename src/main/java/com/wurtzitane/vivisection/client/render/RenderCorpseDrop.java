package com.wurtzitane.vivisection.client.render;

import com.wurtzitane.vivisection.Tags;
import com.wurtzitane.vivisection.common.config.CCConfig;
import com.wurtzitane.vivisection.common.corpse.CorpseItemUtil;
import com.wurtzitane.vivisection.common.corpse.CorpseSnapshot;
import com.wurtzitane.vivisection.common.entity.EntityCorpseDrop;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public final class RenderCorpseDrop extends Render<EntityCorpseDrop> {

    private static final ResourceLocation FALLBACK_TEXTURE =
        new ResourceLocation(Tags.MOD_ID, "textures/item/corpse.png");

    public RenderCorpseDrop(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    public void doRender(
        EntityCorpseDrop entity,
        double x,
        double y,
        double z,
        float entityYaw,
        float partialTicks
    ) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + 0.1D, z);
        GlStateManager.rotate(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        CorpseSnapshot snapshot = CorpseItemUtil.getSnapshot(entity.getItem());
        if (CCConfig.INSTANCE.ENABLE_CORPSE_RENDERING && snapshot != null) {
            CCCorpseRenderUtil.renderWorldCorpse(snapshot, partialTicks, entityYaw, 0.0F);
        } else {
            CCCorpseRenderUtil.renderWorldFallbackItem();
        }
        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCorpseDrop entity) {
        return FALLBACK_TEXTURE;
    }
}
