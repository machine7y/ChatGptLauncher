package com.yuraw.chatgptdesktop.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.yuraw.chatgptdesktop.launch.ChatGptDesktopLauncher;
import org.jetbrains.annotations.NotNull;

public final class RunChatGptDesktopAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project != null) {
            ChatGptDesktopLauncher.launch(project);
        }
    }
}
