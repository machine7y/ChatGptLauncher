package com.yuraw.chatgptdesktop.launch.opener;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.SystemInfo;
import java.io.IOException;

// Hands a URI to the OS, which passes it to the app registered for its
// scheme. One implementation per OS, picked by forCurrentOs().
public interface UriOpener {

    static UriOpener forCurrentOs() {
        if (SystemInfo.isWindows) {
            return new WindowsUriOpener();
        }
        return SystemInfo.isMac ? ExitCodeCheckingUriOpener.mac() : ExitCodeCheckingUriOpener.linux();
    }

    // Failures detected after the call returns are reported to the user by
    // the implementation itself.
    void open(Project project, String uri) throws IOException;
}
