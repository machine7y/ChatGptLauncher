package com.yuraw.chatgptdesktop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChatGptDesktopBundleTest {

    @Test
    void message_includesProjectFolder_whenProjectFolderHasNoParent() {
        String result = ChatGptDesktopBundle.message("launch.error.noParentFolder", "D:/");

        assertThat(result).isEqualTo("Run in Parent Folder is on, but the project folder D:/ has no parent folder. "
                + "Turn the option off and try again.");
    }

    @Test
    void message_asksToInstallChatGpt_whenNoHandlerIsRegistered() {
        String result = ChatGptDesktopBundle.message("launch.error.notInstalled");

        assertThat(result).isEqualTo("The ChatGPT desktop app is not installed: no application is registered for "
                + "codex:// links.\n\nInstall the ChatGPT desktop app and try again.");
    }

    // The output of open / xdg-open often contains quotes and colons, which
    // must reach the user unchanged.
    @Test
    void message_keepsCommandOutput_whenOpenCommandFails() {
        String result = ChatGptDesktopBundle.message("launch.error.notOpened", "gio: codex://x: 'codex' unsupported");

        assertThat(result).isEqualTo("Failed to open ChatGPT Desktop: gio: codex://x: 'codex' unsupported\n\n"
                + "If the ChatGPT desktop app is not installed, install it and try again.");
    }

    @Test
    void message_includesReason_whenCodexFolderCannotBeCreated() {
        String result = ChatGptDesktopBundle.message("createFolder.error", "Access is denied");

        assertThat(result).isEqualTo("Failed to create .codex folder: Access is denied");
    }
}
