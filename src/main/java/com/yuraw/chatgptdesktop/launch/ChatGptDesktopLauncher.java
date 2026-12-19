package com.yuraw.chatgptdesktop.launch;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.yuraw.chatgptdesktop.ChatGptDesktopBundle;
import com.yuraw.chatgptdesktop.launch.opener.ChatGptDesktopNotInstalledException;
import com.yuraw.chatgptdesktop.launch.opener.UriOpener;
import com.yuraw.chatgptdesktop.settings.ChatGptDesktopSettingsState;
import com.yuraw.chatgptdesktop.ui.ChatGptDesktopErrorDialog;
import java.nio.file.Path;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;

public final class ChatGptDesktopLauncher {

    private static final Logger LOG = Logger.getInstance(ChatGptDesktopLauncher.class);

    private ChatGptDesktopLauncher() {
    }

    public static void launch(@NotNull Project project) {
        String basePath = project.getBasePath();
        if (basePath == null) {
            return;
        }

        try {
            boolean runInParentFolder = ChatGptDesktopSettingsState.getInstance(project).isRunInParentFolder();
            Optional<Path> launchDirOptional = LaunchDirectoryResolver.resolve(Path.of(basePath), runInParentFolder);
            if (launchDirOptional.isEmpty()) {
                ChatGptDesktopErrorDialog.showLater(
                        project, ChatGptDesktopBundle.message("launch.error.noParentFolder", basePath));
                return;
            }

            UriOpener.forCurrentOs().open(project, ChatGptDesktopUri.of(launchDirOptional.get()));
        } catch (ChatGptDesktopNotInstalledException e) {
            LOG.warn("The ChatGPT desktop app is not installed", e);
            ChatGptDesktopErrorDialog.showLater(project, e.getMessage());
        } catch (Exception e) {
            // Top-level boundary of a user action: any failure is shown to the user.
            LOG.warn("Failed to open ChatGPT Desktop", e);
            ChatGptDesktopErrorDialog.showLater(project, ChatGptDesktopBundle.message("launch.error", e.getMessage()));
        }
    }
}
