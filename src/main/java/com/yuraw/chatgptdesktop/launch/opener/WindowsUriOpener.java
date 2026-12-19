package com.yuraw.chatgptdesktop.launch.opener;

import com.intellij.openapi.project.Project;
import com.yuraw.chatgptdesktop.ChatGptDesktopBundle;
import com.yuraw.chatgptdesktop.launch.ChatGptDesktopUri;
import com.yuraw.chatgptdesktop.launch.opener.ProtocolHandlerCheck.Registration;
import java.io.IOException;
import java.util.List;

// rundll32 passes the URI as one argument. "cmd /c start" is avoided because
// cmd would parse the "&" that separates the link's parameters. rundll32 exits
// with 0 whether or not a handler exists, so the handler is checked up front.
final class WindowsUriOpener implements UriOpener {

    private static final String RUNDLL32 = "rundll32";
    private static final String FILE_PROTOCOL_HANDLER = "url.dll,FileProtocolHandler";

    private final ProtocolHandlerCheck check;
    private final ProcessStarter processStarter;

    WindowsUriOpener() {
        this(new ShellProtocolHandlerCheck(), WindowsUriOpener::startProcess);
    }

    WindowsUriOpener(ProtocolHandlerCheck check, ProcessStarter processStarter) {
        this.check = check;
        this.processStarter = processStarter;
    }

    @Override
    public void open(Project project, String uri) throws IOException {
        if (check.check(ChatGptDesktopUri.SCHEME) == Registration.NOT_REGISTERED) {
            throw new ChatGptDesktopNotInstalledException(ChatGptDesktopBundle.message("launch.error.notInstalled"));
        }
        processStarter.start(List.of(RUNDLL32, FILE_PROTOCOL_HANDLER, uri));
    }

    private static Process startProcess(List<String> commandLine) throws IOException {
        return new ProcessBuilder(commandLine).start();
    }
}
