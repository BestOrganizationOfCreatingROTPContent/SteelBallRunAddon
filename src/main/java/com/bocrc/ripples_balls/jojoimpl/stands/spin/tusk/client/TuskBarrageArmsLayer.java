package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client;

import com.bocrc.ripples_balls.client.entityrenderer.BarrageArmsLayer;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.NailBarrageAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;

public class TuskBarrageArmsLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends BarrageArmsLayer<T, M> {
    public TuskBarrageArmsLayer(RenderLayerParent<T, M> renderer, HumanoidModel<T> armorModel) {
        super(renderer, armorModel);
    }

    @Override
    protected boolean isBarraging(T entity) {
        StandPower power = StandPower.get(entity);
        if (power == null || power.getSummonedStandEntity() == null) return false;
        EntityActionInstance action = LivingComponentAction.getCurEntityAction(power.getSummonedStandEntity());
        return action instanceof NailBarrageAbility.NailBarrage && action.getPhase() == ActionPhase.PERFORM;
    }

}
