package de.tradeview.client;

import de.tradeview.PreviewPayload;

public interface PreviewScreen {
    void tradeview$accept(PreviewPayload payload);

    /** Called once after the merchant screen's init. */
    void tradeview$initPreview();
}
