package com.yuraw.chatgptdesktop.settings;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;

// Stored per project in <project>/.idea/chatGptDesktopLauncher.xml.
//
// The XML serializer writes the bean properties, so the fields can't be final,
// and the component name, file name and property names must stay as they are,
// or the saved values are lost.
@State(name = "ChatGptDesktopSettings", storages = @Storage("chatGptDesktopLauncher.xml"))
public final class ChatGptDesktopSettingsState implements PersistentStateComponent<ChatGptDesktopSettingsState> {

    private boolean runInParentFolder;

    public static ChatGptDesktopSettingsState getInstance(@NotNull Project project) {
        return project.getService(ChatGptDesktopSettingsState.class);
    }

    public boolean isRunInParentFolder() {
        return runInParentFolder;
    }

    public void setRunInParentFolder(boolean runInParentFolder) {
        this.runInParentFolder = runInParentFolder;
    }

    @Override
    public @NotNull ChatGptDesktopSettingsState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull ChatGptDesktopSettingsState state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}
