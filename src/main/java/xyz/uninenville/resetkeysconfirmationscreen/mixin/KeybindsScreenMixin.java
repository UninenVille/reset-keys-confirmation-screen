package xyz.uninenville.resetkeysconfirmationscreen.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(KeyBindsScreen.class)
public abstract class KeybindsScreenMixin extends OptionsSubScreen {

    @Shadow
    private KeyBindsList keyBindsList;

    public KeybindsScreenMixin(Screen parent, Options options, Component title) {
        super(parent, options, title);
    }

    @ModifyArg(
        method = "addFooter",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;",
            ordinal = 0
        )
    )
    private Button.OnPress modifyResetAllButton(Button.OnPress pressAction) {
        return (_) -> this.minecraft.setScreenAndShow(new ConfirmScreen(
            this::resetKeys,
            Component.translatableWithFallback("controls.resetAll.confirmation.line1", "Your keybindings will be reset to default values."),
            Component.translatableWithFallback("controls.resetAll.confirmation.line2", "Are you sure you want to continue?"),
            Component.translatable("controls.resetAll"),
            Component.translatable("gui.cancel")
        ));
    }

    @Unique
    private void resetKeys(boolean confirmed) {
        if (confirmed) {
            for (KeyMapping keyMapping : this.options.keyMappings) {
                keyMapping.setKey(keyMapping.getDefaultKey());
            }

            this.keyBindsList.refreshEntries();
        }

        this.minecraft.setScreenAndShow(this);
    }
}