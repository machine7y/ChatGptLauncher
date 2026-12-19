package com.yuraw.chatgptdesktop.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.yuraw.chatgptdesktop.ChatGptDesktopBundle;
import org.jetbrains.annotations.Nls;

public final class ChatGptDesktopErrorDialog {

    private ChatGptDesktopErrorDialog() {
    }

    // Safe to call from any thread: the dialog is shown on the EDT.
    public static void showLater(Project project, @Nls String message) {
        ApplicationManager.getApplication().invokeLater(() -> {
            if (!project.isDisposed()) {
                Messages.showErrorDialog(project, message, ChatGptDesktopBundle.message("dialog.title"));
            }
        });
    }
}
