package fixdol.ae2tweaks.mixin.client;

import appeng.client.gui.Icon;
import appeng.client.gui.WidgetContainer;
import appeng.client.gui.me.items.PatternEncodingTermScreen;
import appeng.client.gui.me.items.StonecuttingEncodingPanel;
import appeng.client.gui.widgets.ToggleButton;
import appeng.core.localization.ButtonToolTips;
import appeng.menu.me.items.PatternEncodingTermMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = StonecuttingEncodingPanel.class, remap = false)
public class MixinStonecuttingEncodingPanel {
    @Unique
    private ToggleButton ae2tweaks$substitutions;
    @Unique
    private PatternEncodingTermMenu ae2tweaks$menu;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ae2tweaks$addButton(PatternEncodingTermScreen<?> screen, WidgetContainer widgets, CallbackInfo ci) {
        this.ae2tweaks$menu = screen.getMenu();
        var button = new ToggleButton(Icon.S_SUBSTITUTION_ENABLED, Icon.S_SUBSTITUTION_DISABLED,
                this.ae2tweaks$menu::setSubstitute);
        button.setHalfSize(true);
        button.setDisableBackground(true);
        button.setTooltipOn(List.of(
                ButtonToolTips.SubstitutionsOn.text(),
                ButtonToolTips.SubstitutionsDescEnabled.text()));
        button.setTooltipOff(List.of(
                ButtonToolTips.SubstitutionsOff.text(),
                ButtonToolTips.SubstitutionsDescDisabled.text()));
        widgets.add("stonecuttingSubstitutions", button);
        this.ae2tweaks$substitutions = button;
    }

    @Inject(method = "updateBeforeRender", at = @At("TAIL"))
    private void ae2tweaks$updateButton(CallbackInfo ci) {
        this.ae2tweaks$substitutions.setState(this.ae2tweaks$menu.substitute);
    }

    @Inject(method = "setVisible", at = @At("TAIL"))
    private void ae2tweaks$showButton(boolean visible, CallbackInfo ci) {
        this.ae2tweaks$substitutions.setVisibility(visible);
    }
}
