package com.yuraw.chatgptdesktop.launch.opener;

import java.io.IOException;

// No application is registered for codex:// links. The message is the
// user-facing text from the bundle.
public final class ChatGptDesktopNotInstalledException extends IOException {

    public ChatGptDesktopNotInstalledException(String message) {
        super(message);
    }
}
