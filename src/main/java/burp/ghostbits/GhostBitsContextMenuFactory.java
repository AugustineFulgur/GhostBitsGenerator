package burp.ghostbits;

import burp.IContextMenuFactory;
import burp.IContextMenuInvocation;
import burp.IHttpRequestResponse;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collections;
import java.util.List;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;

public class GhostBitsContextMenuFactory implements IContextMenuFactory {
    private final RequestSelectionReplacer replacer;

    public GhostBitsContextMenuFactory(RequestSelectionReplacer replacer) {
        if (replacer == null) {
            throw new IllegalArgumentException("Replacer must not be null.");
        }
        this.replacer = replacer;
    }

    @Override
    public List<JMenuItem> createMenuItems(final IContextMenuInvocation invocation) {
        if (!shouldShow(invocation)) {
            return null;
        }

        JMenuItem menuItem = new JMenuItem("Generate Ghost Bits");
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyGhostBits(invocation);
            }
        });

        return Collections.singletonList(menuItem);
    }

    private boolean shouldShow(IContextMenuInvocation invocation) {
        if (invocation == null) {
            return false;
        }

        if (invocation.getInvocationContext() != IContextMenuInvocation.CONTEXT_MESSAGE_EDITOR_REQUEST) {
            return false;
        }

        int[] bounds = invocation.getSelectionBounds();
        if (bounds == null || bounds.length != 2 || bounds[0] == bounds[1]) {
            return false;
        }

        IHttpRequestResponse[] messages = invocation.getSelectedMessages();
        return messages != null
            && messages.length > 0
            && messages[0] != null
            && messages[0].getRequest() != null;
    }

    private void applyGhostBits(IContextMenuInvocation invocation) {
        if (!shouldShow(invocation)) {
            return;
        }

        IHttpRequestResponse message = invocation.getSelectedMessages()[0];
        int[] bounds = invocation.getSelectionBounds();
        byte[] original = message.getRequest();

        try {
            byte[] replaced = replacer.replaceSelection(original, bounds[0], bounds[1]);
            message.setRequest(replaced);
        } catch (NonAsciiInputException ex) {
            showError(ex.getMessage());
        } catch (IllegalArgumentException ex) {
            showError("Failed to replace selection: " + ex.getMessage());
        }
    }

    protected void showError(String message) {
        try {
            JOptionPane.showMessageDialog(
                null,
                message,
                "Ghost Bits",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (RuntimeException ignored) {
            // Headless environments cannot display dialogs.
        }
    }
}
