package com.yuraw.chatgptdesktop.launch.opener;

import com.yuraw.chatgptdesktop.ChatGptDesktopBundle;
import com.yuraw.chatgptdesktop.launch.opener.ProtocolHandlerCheck.Registration;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WindowsUriOpenerTest {

    private static final String URI = "codex://threads/new?path=D%3A%5Capp&mode=codex";

    private final List<String> checkedSchemeList = new ArrayList<>();
    private final List<List<String>> startedCommandLineList = new ArrayList<>();

    @ParameterizedTest
    @EnumSource(value = Registration.class, names = {"REGISTERED", "UNKNOWN"})
    void open_startsRundll32WithUriAsOneArgument_whenHandlerIsRegisteredOrUnknown(Registration registration)
            throws IOException {
        WindowsUriOpener opener = createOpener(registration);

        opener.open(null, URI);

        assertThat(startedCommandLineList)
                .containsExactly(List.of("rundll32", "url.dll,FileProtocolHandler", URI));
    }

    @Test
    void open_throwsNotInstalledAndStartsNoProcess_whenHandlerIsNotRegistered() {
        WindowsUriOpener opener = createOpener(Registration.NOT_REGISTERED);

        assertThatThrownBy(() -> opener.open(null, URI))
                .isInstanceOf(ChatGptDesktopNotInstalledException.class)
                .hasMessage(ChatGptDesktopBundle.message("launch.error.notInstalled"));
        assertThat(startedCommandLineList).isEmpty();
    }

    @Test
    void open_asksCheckAboutCodexScheme_whenOpening() throws IOException {
        WindowsUriOpener opener = createOpener(Registration.REGISTERED);

        opener.open(null, URI);

        assertThat(checkedSchemeList).containsExactly("codex");
    }

    private WindowsUriOpener createOpener(Registration registration) {
        return new WindowsUriOpener(
                scheme -> {
                    checkedSchemeList.add(scheme);
                    return registration;
                },
                commandLine -> {
                    startedCommandLineList.add(commandLine);
                    return FakeProcess.finished(0, "");
                });
    }
}
