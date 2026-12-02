package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedStandSkinView;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.client.ui.screen_widgets.PaperCornerTurnOverButton;
import com.github.standobyte.v1_21_4_stuff.GuiScissor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = StandSkinsScreen.class, remap = false)
public class StandSkinsScreenActMixin {
    @Shadow private int scroll;
    @Shadow private List<StandSkinsScreen.SkinView> skinsVisible;
    @Shadow private StandSkinsScreen.SkinFullView skinFullView;

    @Inject(method = "renderContents", at = @At("TAIL"), remap = false)
    private void ripples_balls$renderActCorners(GuiGraphics gui, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        StandSkinsScreen screen = (StandSkinsScreen) (Object) this;
        int windowX = screen.getWindowX(screen);
        int windowY = screen.getWindowY(screen);

        if (skinFullView != null) {
            if (skinFullView.skinView instanceof ActedStandSkinView view) {
                if (view.act > 0) {
                    boolean hovered = mouseX >= windowX && mouseX < windowX + 11 && mouseY >= windowY + 213 && mouseY < windowY + 227;
                    (hovered ? PaperCornerTurnOverButton.TURN_OVER_LEFT_HOVERED : PaperCornerTurnOverButton.TURN_OVER_LEFT).render(gui.pose(), windowX, windowY + 213);
                }
                if (view.act < view.maxAct) {
                    boolean hovered = mouseX >= windowX + 219 && mouseX < windowX + 230 && mouseY >= windowY + 213 && mouseY < windowY + 227;
                    (hovered ? PaperCornerTurnOverButton.TURN_OVER_RIGHT_HOVERED : PaperCornerTurnOverButton.TURN_OVER_RIGHT).render(gui.pose(), windowX + 219, windowY + 213);
                }
            }
            return;
        }

        boolean inside = mouseX >= windowX + 7 && mouseX <= windowX + 208 && mouseY >= windowY + 24 && mouseY <= windowY + 220;
        GuiScissor.enableScissor(gui, windowX + 7, windowY + 24, windowX + 208, windowY + 220);
        for (StandSkinsScreen.SkinView skin : skinsVisible) {
            if (skin instanceof ActedStandSkinView view) {
                int x = windowX + 7 + view.x;
                if (view.act > 0) {
                    int y = windowY + 24 - scroll + view.getLeftCornerY();
                    boolean hovered = inside && mouseX >= x && mouseX < x + 11 && mouseY >= y && mouseY < y + 14;
                    (hovered ? PaperCornerTurnOverButton.TURN_OVER_LEFT_HOVERED : PaperCornerTurnOverButton.TURN_OVER_LEFT).render(gui.pose(), x, y);
                }
                if (view.act < view.maxAct) {
                    int y = windowY + 24 - scroll + view.getRightCornerY();
                    boolean hovered = inside && mouseX >= x + 53 && mouseX < x + 64 && mouseY >= y && mouseY < y + 14;
                    (hovered ? PaperCornerTurnOverButton.TURN_OVER_RIGHT_HOVERED : PaperCornerTurnOverButton.TURN_OVER_RIGHT).render(gui.pose(), x + 53, y);
                }
            }
        }
        gui.disableScissor();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$turnAct(double mouseX, double mouseY, int mouseButton, CallbackInfoReturnable<Boolean> cir) {
        if (mouseButton != 0) return;
        StandSkinsScreen screen = (StandSkinsScreen) (Object) this;
        int windowX = screen.getWindowX(screen);
        int windowY = screen.getWindowY(screen);

        if (skinFullView != null) {
            if (skinFullView.skinView instanceof ActedStandSkinView view) {
                if (view.act > 0 && mouseX >= windowX && mouseX < windowX + 11 && mouseY >= windowY + 213 && mouseY < windowY + 227) {
                    view.act--;
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
                    cir.setReturnValue(true);
                } else if (view.act < view.maxAct && mouseX >= windowX + 219 && mouseX < windowX + 230
                        && mouseY >= windowY + 213 && mouseY < windowY + 227) {
                    view.act++;
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
                    cir.setReturnValue(true);
                }
            }
            return;
        }

        if (mouseX < windowX + 7 || mouseX > windowX + 208 || mouseY < windowY + 24 || mouseY > windowY + 220) return;
        for (StandSkinsScreen.SkinView skin : skinsVisible) {
            if (skin instanceof ActedStandSkinView view) {
                int x = windowX + 7 + view.x;
                int leftY = windowY + 24 - scroll + view.getLeftCornerY();
                int rightY = windowY + 24 - scroll + view.getRightCornerY();
                if (view.act > 0 && mouseX >= x && mouseX < x + 11 && mouseY >= leftY && mouseY < leftY + 14) {
                    view.act--;
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
                    cir.setReturnValue(true);
                    return;
                } else if (view.act < view.maxAct && mouseX >= x + 53 && mouseX < x + 64
                        && mouseY >= rightY && mouseY < rightY + 14) {
                    view.act++;
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }

}
