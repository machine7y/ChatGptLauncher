package com.yuraw.chatgptdesktop.launch;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

// Builds the codex://threads/new link that makes the ChatGPT desktop app open a
// new local chat with a folder as its workspace. The app keeps the codex://
// scheme from the former Codex app.
public final class ChatGptDesktopUri {

    public static final String SCHEME = "codex";

    private static final String PATH_PREFIX = SCHEME + "://threads/new?path=";
    // Without it the new chat opens in whatever mode the app is showing, often
    // the ChatGPT chat. Not documented by OpenAI: the app's link parser accepts
    // mode=chat|work|codex, and ignores the whole link for any other value.
    private static final String CODEX_MODE_SUFFIX = "&mode=codex";

    private ChatGptDesktopUri() {
    }

    public static String of(Path dir) {
        return PATH_PREFIX + encode(dir.toAbsolutePath().normalize().toString()) + CODEX_MODE_SUFFIX;
    }

    // URLEncoder follows the form rules and writes a space as "+", which a
    // URI query component reads literally.
    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
