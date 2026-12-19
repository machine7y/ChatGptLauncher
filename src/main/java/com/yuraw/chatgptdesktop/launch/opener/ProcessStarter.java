package com.yuraw.chatgptdesktop.launch.opener;

import java.io.IOException;
import java.util.List;

// Starts an OS process; a seam so openers can be tested without running one.
@FunctionalInterface
interface ProcessStarter {

    Process start(List<String> commandLine) throws IOException;
}
