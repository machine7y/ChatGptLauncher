package com.yuraw.chatgptdesktop;

import com.intellij.DynamicBundle;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.PropertyKey;

public final class ChatGptDesktopBundle {

    @NonNls
    private static final String BUNDLE = "messages.ChatGptDesktopBundle";

    private static final DynamicBundle INSTANCE = new DynamicBundle(ChatGptDesktopBundle.class, BUNDLE);

    private ChatGptDesktopBundle() {
    }

    public static @NotNull @Nls String message(
            @NotNull @PropertyKey(resourceBundle = BUNDLE) String key,
            Object @NotNull ... params) {
        return INSTANCE.getMessage(key, params);
    }
}
