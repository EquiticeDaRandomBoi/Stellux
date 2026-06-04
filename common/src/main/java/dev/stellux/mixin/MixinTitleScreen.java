package dev.stellux.mixin;

import dev.stellux.gui.StelluxScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class MixinTitleScreen extends Screen {

    protected MixinTitleScreen() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void stellux$addButton(CallbackInfo ci) {
        int btnW = 60;
        int btnH = 16;
        addRenderableWidget(
            Button.builder(Component.literal("Stellux"), btn -> {
                minecraft.setScreen(new StelluxScreen(this));
            })
            .pos(width - btnW - 4, height - btnH - 28)
            .size(btnW, btnH)
            .build()
        );
    }
}
