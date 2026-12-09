package de.tradeview.mixin;

import de.tradeview.client.PreviewScreen;
import de.tradeview.client.TradeRerollScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Since 26.4 MerchantScreen no longer overrides init(), so its widgets are added after the inherited one.
@Mixin(AbstractContainerScreen.class)
public abstract class MerchantScreenInitMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void tradeview$initMerchant(CallbackInfo ci) {
        if (this instanceof PreviewScreen preview) preview.tradeview$initPreview();
        if (this instanceof TradeRerollScreen reroll) reroll.tradeview$initReroll();
    }
}
