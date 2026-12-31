package fixdol.ae2tweaks.mixin.client;

import appeng.client.gui.Icon;
import appeng.client.gui.WidgetContainer;
import appeng.client.gui.me.items.PatternEncodingTermScreen;
import appeng.client.gui.me.items.ProcessingEncodingPanel;
import appeng.client.gui.widgets.ToggleButton;
import appeng.core.localization.ButtonToolTips;
import appeng.menu.me.items.PatternEncodingTermMenu;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = ProcessingEncodingPanel.class, remap = false)
public class MixinProcessingEncodingPanel {
    @Unique
    private ToggleButton ae2tweaks$substitutions;
    @Unique
    private ToggleButton ae2tweaks$fluidSubstitutions;
    @Unique
    private PatternEncodingTermMenu ae2tweaks$menu;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ae2tweaks$addButtons(PatternEncodingTermScreen<?> screen, WidgetContainer widgets, CallbackInfo ci) {
        this.ae2tweaks$menu = screen.getMenu();

        var items = new ToggleButton(Icon.S_SUBSTITUTION_ENABLED, Icon.S_SUBSTITUTION_DISABLED,
                this.ae2tweaks$menu::setSubstitute);
        items.setHalfSize(true);
        items.setDisableBackground(true);
        items.setTooltipOn(List.of(ButtonToolTips.SubstitutionsOn.text(),
                Component.translatable("gui.ae2tweaks.substitutions.on")));
        items.setTooltipOff(List.of(ButtonToolTips.SubstitutionsOff.text(),
                Component.translatable("gui.ae2tweaks.substitutions.off")));
        widgets.add("processingSubstitutions", items);
        this.ae2tweaks$substitutions = items;

        var fluids = new ToggleButton(Icon.S_FLUID_SUBSTITUTION_ENABLED, Icon.S_FLUID_SUBSTITUTION_DISABLED,
                this.ae2tweaks$menu::setSubstituteFluids);
        fluids.setHalfSize(true);
        fluids.setDisableBackground(true);
        fluids.setTooltipOn(List.of(ButtonToolTips.FluidSubstitutions.text(),
                Component.translatable("gui.ae2tweaks.fluid_substitutions.on")));
        fluids.setTooltipOff(List.of(ButtonToolTips.FluidSubstitutions.text(),
                Component.translatable("gui.ae2tweaks.fluid_substitutions.off")));
        widgets.add("processingFluidSubstitutions", fluids);
        this.ae2tweaks$fluidSubstitutions = fluids;
    }

    @Inject(method = "updateBeforeRender", at = @At("TAIL"))
    private void ae2tweaks$updateButtons(CallbackInfo ci) {
        this.ae2tweaks$substitutions.setState(this.ae2tweaks$menu.substitute);
        this.ae2tweaks$fluidSubstitutions.setState(this.ae2tweaks$menu.substituteFluids);
    }

    @Inject(method = "setVisible", at = @At("TAIL"))
    private void ae2tweaks$showButtons(boolean visible, CallbackInfo ci) {
        this.ae2tweaks$substitutions.setVisibility(visible);
        this.ae2tweaks$fluidSubstitutions.setVisibility(visible);
    }
}
