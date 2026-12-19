package com.yuraw.chatgptdesktop.launch.opener;

import com.yuraw.chatgptdesktop.launch.opener.ProtocolHandlerCheck.Registration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import static org.assertj.core.api.Assertions.assertThat;

class ShellProtocolHandlerCheckTest {

    private static final int S_OK = 0;
    private static final int ERROR_NO_ASSOCIATION_HRESULT = 0x80070483;
    private static final int E_FAIL = 0x80004005;

    @Test
    void toRegistration_returnsRegistered_whenSucceededWithProgId() {
        Registration registration = ShellProtocolHandlerCheck.toRegistration(S_OK, "AppX1234567890abcdef");

        assertThat(registration).isEqualTo(Registration.REGISTERED);
    }

    @Test
    void toRegistration_returnsUnknown_whenSucceededWithEmptyResult() {
        Registration registration = ShellProtocolHandlerCheck.toRegistration(S_OK, "");

        assertThat(registration).isEqualTo(Registration.UNKNOWN);
    }

    @Test
    void toRegistration_returnsNotRegistered_whenNoAssociationHresult() {
        Registration registration = ShellProtocolHandlerCheck.toRegistration(ERROR_NO_ASSOCIATION_HRESULT, "");

        assertThat(registration).isEqualTo(Registration.NOT_REGISTERED);
    }

    @Test
    void toRegistration_returnsUnknown_whenOtherHresult() {
        Registration registration = ShellProtocolHandlerCheck.toRegistration(E_FAIL, "");

        assertThat(registration).isEqualTo(Registration.UNKNOWN);
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    void check_returnsNotRegistered_whenSchemeIsMadeUp() {
        Registration registration = new ShellProtocolHandlerCheck().check("no-such-scheme-7f3a9c");

        assertThat(registration).isEqualTo(Registration.NOT_REGISTERED);
    }
}
