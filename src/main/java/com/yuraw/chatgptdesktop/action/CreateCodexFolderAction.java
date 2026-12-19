package com.yuraw.chatgptdesktop.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.yuraw.chatgptdesktop.ChatGptDesktopBundle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.jetbrains.annotations.NotNull;

// Creates the .codex folder, where Codex in the ChatGPT app reads project-level
// settings, in the project folder. "Run in Parent Folder" does not apply here.
public final class CreateCodexFolderAction extends AnAction {

    private static final Logger LOG = Logger.getInstance(CreateCodexFolderAction.class);

    private static final String CODEX_FOLDER_NAME = ".codex";

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        String basePath = project == null ? null : project.getBasePath();
        if (basePath == null) {
            return;
        }

        Path codexDir = Path.of(basePath, CODEX_FOLDER_NAME);
        String title = ChatGptDesktopBundle.message("dialog.title");
        if (Files.exists(codexDir)) {
            Messages.showInfoMessage(project, ChatGptDesktopBundle.message("createFolder.alreadyExists"), title);
            return;
        }

        try {
            Files.createDirectory(codexDir);
            LocalFileSystem.getInstance().refreshAndFindFileByNioFile(codexDir);
        } catch (IOException ex) {
            LOG.warn("Failed to create .codex folder", ex);
            String message = ChatGptDesktopBundle.message("createFolder.error", ex.getMessage());
            Messages.showErrorDialog(project, message, title);
        }
    }
}
