package com.heaper.client.mixin;

import com.handicap.client.HandicapSettingsScreen;
import com.heaper.HandicapExtras;
import com.heaper.multiplayer.MultiplayerSetting;
import com.heaper.client.ClientMultiplayerSetting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandicapSettingsScreen.class)
public abstract class HandicapSettingsScreenMixin extends Screen {
    @Unique private static final String ANCHOR = "Disabled handicaps...";
    @Unique private static final int VALUE_COLOR = 0xF2A0A3;

    @Shadow private static int tab;
    @Shadow private boolean inWorld;
    @Shadow private boolean editRules;

    @Unique private Button handicap_extras$multiplayer;

    protected HandicapSettingsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void handicap_extras$addMultiplayerToggle(CallbackInfo ci) {
        handicap_extras$multiplayer = null;
        if (tab != 1) {
            return;
        }
        Button anchor = null;
        for (GuiEventListener child : children()) {
            if (child instanceof Button b && b.getMessage().getString().equals(ANCHOR)) {
                anchor = b;
                break;
            }
        }
        if (anchor == null) {
            HandicapExtras.LOGGER.warn("Couldn't find Handicap's \"{}\" button; multiplayer toggle not added", ANCHOR);
            return;
        }
        boolean edit = inWorld && editRules;
        handicap_extras$multiplayer = addRenderableWidget(Button.builder(Component.empty(), b -> handicap_extras$toggle())
                .bounds(anchor.getX() + 160, anchor.getY(), 150, 20)
                .tooltip(Tooltip.create(Component.translatable(edit
                        ? "handicap_extras.settings.multiplayer.tooltip"
                        : "handicap_extras.settings.multiplayer.locked")))
                .build());
        handicap_extras$multiplayer.active = edit;
        handicap_extras$updateLabel();
    }

    @Inject(method = "refresh", at = @At("TAIL"))
    private void handicap_extras$refreshMultiplayer(CallbackInfo ci) {
        handicap_extras$updateLabel();
    }

    @Unique
    private void handicap_extras$updateLabel() {
        Button button = handicap_extras$multiplayer;
        if (button == null) {
            return;
        }
        Component value = Component.translatable("handicap_extras.settings.multiplayer." +
                (ClientMultiplayerSetting.enabled ? "on" : "off"));
        if (button.active) {
            value = value.copy().withColor(VALUE_COLOR);
        }
        button.setMessage(Component.translatable("handicap_extras.settings.multiplayer", value));
    }

    @Unique
    private void handicap_extras$toggle() {
        HandicapSettingsScreen.send(MultiplayerSetting.KEY, ClientMultiplayerSetting.enabled ? 0 : 1);
    }
}
