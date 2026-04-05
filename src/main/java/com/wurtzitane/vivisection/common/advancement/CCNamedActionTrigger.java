package com.wurtzitane.vivisection.common.advancement;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.advancements.ICriterionTrigger;
import net.minecraft.advancements.PlayerAdvancements;
import net.minecraft.advancements.critereon.AbstractCriterionInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CCNamedActionTrigger implements ICriterionTrigger<CCNamedActionTrigger.Instance> {

    private final ResourceLocation id;
    private final Map<PlayerAdvancements, Listeners> listeners = Maps.newHashMap();

    public CCNamedActionTrigger(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancementsIn, Listener<Instance> listener) {
        Listeners triggerListeners = this.listeners.get(playerAdvancementsIn);
        if (triggerListeners == null) {
            triggerListeners = new Listeners(playerAdvancementsIn);
            this.listeners.put(playerAdvancementsIn, triggerListeners);
        }
        triggerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancementsIn, Listener<Instance> listener) {
        Listeners triggerListeners = this.listeners.get(playerAdvancementsIn);
        if (triggerListeners == null) {
            return;
        }
        triggerListeners.remove(listener);
        if (triggerListeners.isEmpty()) {
            this.listeners.remove(playerAdvancementsIn);
        }
    }

    @Override
    public void removeAllListeners(PlayerAdvancements playerAdvancementsIn) {
        this.listeners.remove(playerAdvancementsIn);
    }

    @Override
    public Instance deserializeInstance(JsonObject json, JsonDeserializationContext context) {
        String rawAction = JsonUtils.getString(json, "action", "");
        return new Instance(this.id, rawAction.isEmpty() ? null : CCAdvancements.action(rawAction));
    }

    public void trigger(EntityPlayerMP player, ResourceLocation actionId) {
        if (player == null || actionId == null) {
            return;
        }
        Listeners triggerListeners = this.listeners.get(player.getAdvancements());
        if (triggerListeners != null) {
            triggerListeners.trigger(actionId);
        }
    }

    public static final class Instance extends AbstractCriterionInstance {

        @Nullable
        private final ResourceLocation actionId;

        public Instance(ResourceLocation triggerId, @Nullable ResourceLocation actionId) {
            super(triggerId);
            this.actionId = actionId;
        }

        public boolean test(ResourceLocation actualAction) {
            return this.actionId == null || this.actionId.equals(actualAction);
        }
    }

    private static final class Listeners {

        private final PlayerAdvancements playerAdvancements;
        private final Set<Listener<Instance>> listeners = Sets.newHashSet();

        private Listeners(PlayerAdvancements playerAdvancements) {
            this.playerAdvancements = playerAdvancements;
        }

        private boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        private void add(Listener<Instance> listener) {
            this.listeners.add(listener);
        }

        private void remove(Listener<Instance> listener) {
            this.listeners.remove(listener);
        }

        private void trigger(ResourceLocation actionId) {
            List<Listener<Instance>> matches = null;
            for (Listener<Instance> listener : this.listeners) {
                if (listener.getCriterionInstance().test(actionId)) {
                    if (matches == null) {
                        matches = Lists.newArrayList();
                    }
                    matches.add(listener);
                }
            }
            if (matches == null) {
                return;
            }
            for (Listener<Instance> listener : matches) {
                listener.grantCriterion(this.playerAdvancements);
            }
        }
    }
}
