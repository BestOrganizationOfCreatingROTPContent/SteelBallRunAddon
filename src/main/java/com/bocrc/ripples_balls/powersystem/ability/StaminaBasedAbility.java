package com.bocrc.ripples_balls.powersystem.ability;

public interface StaminaBasedAbility {
    float getStaminaCost();

    default boolean requiresUseStamina() {
        return false;
    }
}
