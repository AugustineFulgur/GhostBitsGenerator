package burp;

import burp.ghostbits.GhostBitsContextMenuFactory;
import burp.ghostbits.GhostBitsEncoder;
import burp.ghostbits.RequestSelectionReplacer;

public class BurpExtender implements IBurpExtender {
    @Override
    public void registerExtenderCallbacks(IBurpExtenderCallbacks callbacks) {
        callbacks.setExtensionName("Ghost Bits Generator");
        callbacks.registerContextMenuFactory(
            new GhostBitsContextMenuFactory(
                new RequestSelectionReplacer(new GhostBitsEncoder())
            )
        );
    }
}
