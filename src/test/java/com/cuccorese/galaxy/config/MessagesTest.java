package com.cuccorese.galaxy.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MessagesTest {

    @Test
    void testMessagesInitAndGet() {
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("test.code"), any(), any())).thenReturn("Test Message");

        Messages messages = new Messages();
        ReflectionTestUtils.setField(messages, "messageSource", messageSource);
        ReflectionTestUtils.invokeMethod(messages, "init");

        String result = messages.get("test.code");
        assertEquals("Test Message", result);
    }
}
