package com.yuraw.chatgptdesktop.launch.opener;

// Tells whether the OS has an application registered for a URI scheme.
@FunctionalInterface
interface ProtocolHandlerCheck {

    Registration check(String scheme);

    enum Registration {
        REGISTERED,
        NOT_REGISTERED,
        // The check itself failed; the caller should open the URI anyway.
        UNKNOWN
    }
}
