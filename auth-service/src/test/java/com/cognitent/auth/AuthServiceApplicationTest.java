package com.cognitent.auth;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthServiceApplicationTest {

    @Test
    void virtualThreadsAreSupportedOnJava21() {
        Thread virtualThread = Thread.ofVirtual().unstarted(() -> {});
        assertThat(virtualThread.isVirtual()).isTrue();
    }
}
