package com.fmuiapps.axon.integrations.adapter.out.client.mail;

import com.fmuiapps.axon.integrations.application.port.out.MailPort;
import com.fmuiapps.axon.integrations.domain.exception.mail.MailDeliveryException;
import com.fmuiapps.axon.integrations.domain.model.mail.MailMessage;
import io.quarkiverse.mailpit.test.InjectMailbox;
import io.quarkiverse.mailpit.test.Mailbox;
import io.quarkiverse.mailpit.test.WithMailbox;
import io.quarkiverse.mailpit.test.model.Message;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@QuarkusTest
@WithMailbox
public class MailAdapterTest {
    @InjectMailbox
    Mailbox mailbox;
    @Inject
    MailPort mailPort;
    @ConfigProperty(name = "axon.mail.from")
    String from;

    @Test
    public void testSendMail() {
        MailMessage mailMessage = new MailMessage("me@axon.it", "test invio", "mail di test");
        mailPort.send(mailMessage);

        Message message = mailbox.findFirst(from);
        assertThat(message,notNullValue());
        assertThat(message.getTo().get(0).getAddress(), is("me@axon.it"));
        assertThat(message.getSubject(), is("test invio"));
        assertThat(message.getText(), is("mail di test\r\n"));
    }
    @Test
    public void testSendMailWithException() {
        MailMessage mailMessage = new MailMessage("me", "test invio", "mail di test");
        assertThrows(MailDeliveryException.class, () -> mailPort.send(mailMessage));
    }
}
