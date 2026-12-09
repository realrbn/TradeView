package de.tradeview.mixin;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MerchantScreen.class)
public interface MerchantScreenAccessor {
    @Accessor("selectedOfferIndex") int tradeview$selectedTrade();
    /** Auto-fills the payment slots and sends the SelectTrade packet, exactly like clicking the row. */
    @Invoker("selectTrade") void tradeview$selectTrade(int index);
}
