package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import org.jetbrains.annotations.NotNull;

public class ChocolateDiscoStandEffect extends StandEffectInstance {
    public ChocolateDiscoStandEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    private int x;
    private int y;
    private double[][][] field = new double[11][11][3];

//    private void countField(){
//        for (int i = 0; i < 11; i++) {
//            for (int j = 0; j < 11; j++) {
//                field[i][j][0] =
//            }
//        }
//    }

    @Override
    protected void start() {

    }
    @Override
    protected void tick() {

    }
    @Override
    protected void stop() {

    }
}
