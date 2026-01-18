package org.notionsmp.twistmycraft.mixin;

import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.options.OptionsScreen;
import net.minecraft.client.gui.widget.AbstractButtonWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.resource.language.LanguageDefinition;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import org.notionsmp.twistmycraft.challenge.ChallengeType;
import org.notionsmp.twistmycraft.client.ClientChallengeState;
import org.notionsmp.twistmycraft.client.StreamerOptionsScreen;
import org.notionsmp.twistmycraft.mixin.accessor.ScreenAccessor;
import org.notionsmp.twistmycraft.mixin.invoker.ScreenInvoker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public class MixinOptionsScreen {

    @Inject(method = "init()V", at = @At("RETURN"))
    private void disableButtons(CallbackInfo ci) {
        OptionsScreen self = (OptionsScreen)(Object)this;
        ((ScreenInvoker) self).invokeAddButton(
                new ButtonWidget(
                        0,
                        0,
                        100,
                        20,
                        new LiteralText("Streamer"),
                        b -> ((ScreenAccessor) self)
                                .getClient()
                                .openScreen(new StreamerOptionsScreen(self))
                )
        );
        if (ClientChallengeState.active == null) return;

        ScreenAccessor accessor = (ScreenAccessor)(Object)this;
        for (AbstractButtonWidget widget : accessor.getButtons()) {
            String text = widget.getMessage().getString().toLowerCase();

            if (widget instanceof ButtonWidget) {
                ButtonWidget b = (ButtonWidget) widget;

                if (b.getMessage() instanceof TranslatableText) {
                    TranslatableText translatable = (TranslatableText) b.getMessage();
                    String key = translatable.getKey();

                    if ((ClientChallengeState.active.name().equals("INVERTED_KEYS") || ClientChallengeState.active.name().equals("INVERTED_MOUSE")) && key.contains("controls")) {
                        b.active = false;
                    }

                    if (ClientChallengeState.active.name().equals("INVERTED_MOUSE") && key.contains("mouse")) {
                        b.active = false;
                    }

                    if (ClientChallengeState.active.name().equals("RANDOM_LANGUAGE") && key.contains("language")) {
                        b.active = false;
                    }
                }
                else if (ClientChallengeState.active.name().equals("INVERTED_KEYS") && (text.contains("controls") || text.contains("key"))) {
                    b.active = false;
                }

                if (ClientChallengeState.active.name().equals("INVERTED_MOUSE") && text.contains("mouse")) {
                    b.active = false;
                }
            }
            else if (widget instanceof SliderWidget) {
                SliderWidget slider = (SliderWidget) widget;
                if ((ClientChallengeState.active.equals(ChallengeType.QUAKE_FOV) || ClientChallengeState.active.equals(ChallengeType.UPSIDE_DOWN)) && text.contains("fov")) {
                    slider.active = false;
                }
            }
        }
    }
}