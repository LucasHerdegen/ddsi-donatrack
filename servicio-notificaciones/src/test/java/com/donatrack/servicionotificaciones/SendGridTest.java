package com.donatrack.servicionotificaciones;

import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.SendGrid;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class SendGridTest {

    @Test
    public void testEmailConstructorWithEmpty() {
        new Email("");
    }

    @Test
    public void testSendGridConstructorWithEmpty() {
        new SendGrid("");
    }
}
