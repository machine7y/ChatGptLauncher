package com.yuraw.chatgptdesktop.launch.opener;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.yuraw.chatgptdesktop.ChatGptDesktopBundle;
import com.yuraw.chatgptdesktop.ui.ChatGptDesktopErrorDialog;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

// macOS "open" and Linux "xdg-open" differ only in the executable name: both
// exit non-zero when no application handles the URI.
final class ExitCodeCheckingUriOpener implements UriOpener {

    private static final Logger LOG = Logger.getInstance(ExitCodeCheckingUriOpener.class);

    private static final String MAC_EXECUTABLE = "open";
    private static final String LINUX_EXECUTABLE = "xdg-open";
    private static final Duration OPEN_TIMEOUT = Duration.ofSeconds(30);

    private final String executable;
    private final ProcessStarter processStarter;
    private final Executor backgroundExecutor;
    private final BiConsumer<Project, String> errorReporter;

    static ExitCodeCheckingUriOpener mac() {
        return forExecutable(MAC_EXECUTABLE);
    }

    static ExitCodeCheckingUriOpener linux() {
        return forExecutable(LINUX_EXECUTABLE);
    }

    // backgroundExecutor runs the wait for the process; errorReporter shows a
    // failure message to the user.
    ExitCodeCheckingUriOpener(
            String executable,
            ProcessStarter processStarter,
            Executor backgroundExecutor,
            BiConsumer<Project, String> errorReporter) {
        this.executable = executable;
        this.processStarter = processStarter;
        this.backgroundExecutor = backgroundExecutor;
        this.errorReporter = errorReporter;
    }

    @Override
    public void open(Project project, String uri) throws IOException {
        Process process = processStarter.start(List.of(executable, uri));

        // The opener may take a while to find the handler, so wait for it off
        // the UI thread and report a failure that would otherwise go unnoticed.
        backgroundExecutor.execute(() -> reportFailure(project, process));
    }

    private static ExitCodeCheckingUriOpener forExecutable(String executable) {
        return new ExitCodeCheckingUriOpener(
                executable,
                ExitCodeCheckingUriOpener::startProcess,
                task -> ApplicationManager.getApplication().executeOnPooledThread(task),
                ChatGptDesktopErrorDialog::showLater);
    }

    private static Process startProcess(List<String> commandLine) throws IOException {
        return new ProcessBuilder(commandLine).redirectErrorStream(true).start();
    }

    private void reportFailure(Project project, Process process) {
        try {
            if (!process.waitFor(OPEN_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)) {
                process.destroy();
            } else if (process.exitValue() != 0) {
                String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
                LOG.warn(executable + " failed (" + process.exitValue() + "): " + output);
                errorReporter.accept(project, ChatGptDesktopBundle.message("launch.error.notOpened", output));
            }
        } catch (IOException e) {
            LOG.warn("Failed to read " + executable + " output", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
