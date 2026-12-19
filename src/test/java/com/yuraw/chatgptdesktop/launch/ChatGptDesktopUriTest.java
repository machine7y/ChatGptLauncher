package com.yuraw.chatgptdesktop.launch;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class ChatGptDesktopUriTest {

    private static final String ROUTE = "codex://threads/new?";
    private static final String PATH_PARAMETER_PREFIX = "path=";
    private static final String CODEX_MODE_PARAMETER = "mode=codex";
    private static final String PARAMETER_SEPARATOR = "&";

    @TempDir
    Path tempDir;

    @Test
    @EnabledOnOs(OS.WINDOWS)
    void of_encodesBackslashesColonAndSpaces_whenPathIsWindowsPathWithSpaces() {
        String uri = ChatGptDesktopUri.of(Path.of("D:\\My Projects\\app"));

        assertThat(uri).isEqualTo("codex://threads/new?path=D%3A%5CMy%20Projects%5Capp&mode=codex");
    }

    @Test
    void of_encodesFolderAsUtf8_whenPathHasSpacesAndCyrillic() {
        Path dir = tempDir.resolve("мой проект");

        String uri = ChatGptDesktopUri.of(dir);

        assertThat(rawPathParameter(uri)).endsWith("%D0%BC%D0%BE%D0%B9%20%D0%BF%D1%80%D0%BE%D0%B5%D0%BA%D1%82");
        assertThat(decodedPath(uri)).isEqualTo(dir.toAbsolutePath().toString());
    }

    // A folder name may contain characters that would otherwise start a new
    // parameter (&), a fragment (#) or read as a space (+).
    @Test
    void of_encodesUrlCharacters_whenFolderNameHasThem() {
        Path dir = tempDir.resolve("a&b #1+c=d%");

        String uri = ChatGptDesktopUri.of(dir);

        assertThat(rawPathParameter(uri)).endsWith("a%26b%20%231%2Bc%3Dd%25");
        assertThat(uri).doesNotContain("+");
        assertThat(decodedPath(uri)).isEqualTo(dir.toAbsolutePath().toString());
    }

    // The new chat must open empty and in Codex: no prompt, no originUrl that
    // could pick another workspace, and the mode that switches away from Chat.
    @Test
    void of_hasOnlyPathAndCodexModeParameters_whenFolderIsGiven() {
        Path dir = tempDir.resolve("app");

        String uri = ChatGptDesktopUri.of(dir);

        assertThat(uri).startsWith(ROUTE);
        assertThat(parameterList(uri)).hasSize(2).element(1).isEqualTo(CODEX_MODE_PARAMETER);
        assertThat(parameterList(uri).get(0)).startsWith(PATH_PARAMETER_PREFIX);
    }

    @Test
    void of_usesAbsoluteNormalizedFolder_whenPathIsRelativeWithParentSegment() {
        Path dir = Path.of("first", "..", "second");

        String uri = ChatGptDesktopUri.of(dir);

        Path expected = Path.of("second").toAbsolutePath();
        assertThat(decodedPath(uri)).isEqualTo(expected.toString());
    }

    private static List<String> parameterList(String uri) {
        return List.of(uri.substring(ROUTE.length()).split(PARAMETER_SEPARATOR));
    }

    private static String rawPathParameter(String uri) {
        return parameterList(uri).get(0).substring(PATH_PARAMETER_PREFIX.length());
    }

    private static String decodedPath(String uri) {
        return URLDecoder.decode(rawPathParameter(uri), StandardCharsets.UTF_8);
    }
}
