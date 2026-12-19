package com.yuraw.chatgptdesktop.launch.opener;

import com.intellij.openapi.diagnostic.Logger;
import com.sun.jna.Native;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

// Asks the Windows shell which application owns a URI scheme. Only the ProgID
// is queried: the ChatGPT app is an MSIX package, and for those the command and
// executable queries fail even though the link works.
final class ShellProtocolHandlerCheck implements ProtocolHandlerCheck {

    private static final Logger LOG = Logger.getInstance(ShellProtocolHandlerCheck.class);

    private static final int ASSOCF_IS_PROTOCOL = 0x1000;
    private static final int ASSOCSTR_PROGID = 20;
    private static final int BUFFER_LENGTH = 1024;
    private static final int S_OK = 0;
    // ERROR_NO_ASSOCIATION (1155) as an HRESULT.
    private static final int NO_ASSOCIATION = 0x80070483;

    @Override
    public Registration check(String scheme) {
        Registration registration;
        try {
            char[] buffer = new char[BUFFER_LENGTH];
            IntByReference length = new IntByReference(BUFFER_LENGTH);
            int hresult = ShellLibraryHolder.LIBRARY.AssocQueryStringW(
                    ASSOCF_IS_PROTOCOL, ASSOCSTR_PROGID, new WString(scheme), null, buffer, length);
            registration = toRegistration(hresult, Native.toString(buffer));
        } catch (LinkageError | RuntimeException e) {
            LOG.warn("Could not check the handler of the " + scheme + " scheme", e);
            registration = Registration.UNKNOWN;
        }
        return registration;
    }

    static Registration toRegistration(int hresult, String result) {
        Registration registration = Registration.UNKNOWN;
        if (hresult == S_OK) {
            registration = result.isEmpty() ? Registration.UNKNOWN : Registration.REGISTERED;
        } else if (hresult == NO_ASSOCIATION) {
            registration = Registration.NOT_REGISTERED;
        } else {
            LOG.warn("AssocQueryStringW failed with HRESULT 0x" + Integer.toHexString(hresult));
        }
        return registration;
    }

    interface ShellLibrary extends StdCallLibrary {

        int AssocQueryStringW(
                int flags, int str, WString association, WString extra, char[] out, IntByReference outLength);
    }

    // Loaded on the first check, so other operating systems never touch shlwapi.
    private static final class ShellLibraryHolder {

        static final ShellLibrary LIBRARY = Native.load("shlwapi", ShellLibrary.class);
    }
}
