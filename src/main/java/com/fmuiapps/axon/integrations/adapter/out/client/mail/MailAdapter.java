package com.fmuiapps.axon.integrations.adapter.out.client.mail;

import com.fmuiapps.axon.integrations.application.port.out.MailPort;
import com.fmuiapps.axon.integrations.domain.exception.mail.MailDeliveryException;
import com.fmuiapps.axon.integrations.domain.model.mail.MailMessage;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.Dependent;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.List;

@Dependent
public class MailAdapter implements MailPort {
    private final Mailer mailer;
    private final String from;

    public MailAdapter(Mailer mailer, @ConfigProperty(name = "axon.mail.from") String from) {
        this.mailer = mailer;
        this.from = from;
    }

    @Override
    public void send(MailMessage message) {
        try {

            Mail m = new Mail();
            m.setFrom(this.from);
            m.setTo(List.of(message.recipient()));
            m.setText(message.text());
            m.setSubject(message.subject());
            mailer.send(m);
        } catch (Exception e) {
            throw new MailDeliveryException(e);
        }
    }
}
