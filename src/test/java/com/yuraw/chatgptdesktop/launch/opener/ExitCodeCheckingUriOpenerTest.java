package com.yuraw.chatgptdesktop.launch.opener;

import com.yuraw.chatgptdesktop.ChatGptDesktopBundle;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class ExitCodeCheckingUriOpenerTest {

    private static final String URI = "codex://threads/new?path=%2Ftmp&mode=codex";

    private final List<List<String>> startedCommandLineList = new ArrayList<>();
    private final List<String> reportedErrorList = new ArrayList<>();

    @ParameterizedTest
    @ValueSource(strings = {"open", "xdg-open"})
    void open_startsExecutableWithUriAsOneArgument_whenOpenerIsCreated(String executable) throws IOException {
        ExitCodeCheckingUriOpener opener = createOpener(executable, FakeProcess.finished(0, ""));

        opener.open(null, URI);

        assertThat(startedCommandLineList).containsExactly(List.of(executable, URI));
    }

    @Test
    void open_reportsNothing_whenProcessExitsWithZero() throws IOException {
        ExitCodeCheckingUriOpener opener = createOpener("open", FakeProcess.finished(0, "some output"));

        opener.open(null, URI);

        assertThat(reportedErrorList).isEmpty();
    }

    @Test
    void open_reportsNotOpenedWithStrippedOutput_whenProcessExitsWithNonZero() throws IOException {
        ExitCodeCheckingUriOpener opener = createOpener("xdg-open", FakeProcess.finished(3, "  no handler \n"));

        opener.open(null, URI);

        assertThat(reportedErrorList)
                .containsExactly(ChatGptDesktopBundle.message("launch.error.notOpened", "no handler"));
    }

    @Test
    void open_destroysProcessAndReportsNothing_whenProcessTimesOut() throws IOException {
        FakeProcess process = FakeProcess.neverFinishing();
        ExitCodeCheckingUriOpener opener = createOpener("open", process);

        opener.open(null, URI);

        assertThat(process.isDestroyed()).isTrue();
        assertThat(reportedErrorList).isEmpty();
    }

    @Test
    void open_restoresInterruptFlagAndReportsNothing_whenWaitIsInterrupted() throws IOException {
        ExitCodeCheckingUriOpener opener = createOpener("open", FakeProcess.interruptedWhileWaiting());

        opener.open(null, URI);

        assertThat(Thread.interrupted()).isTrue();
        assertThat(reportedErrorList).isEmpty();
    }

    @Test
    void open_reportsNothing_whenFailedProcessOutputCannotBeRead() throws IOException {
        ExitCodeCheckingUriOpener opener = createOpener("open", FakeProcess.finishedWithUnreadableOutput(1));

        opener.open(null, URI);

        assertThat(reportedErrorList).isEmpty();
    }

    // The executor runs the wait inline, so open() returns after the report.
    private ExitCodeCheckingUriOpener createOpener(String executable, FakeProcess process) {
        return new ExitCodeCheckingUriOpener(
                executable,
                commandLine -> {
                    startedCommandLineList.add(commandLine);
                    return process;
                },
                Runnable::run,
                (project, message) -> reportedErrorList.add(message));
    }
}
