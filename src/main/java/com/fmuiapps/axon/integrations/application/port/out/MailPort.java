package com.fmuiapps.axon.integrations.application.port.out;

import com.fmuiapps.axon.integrations.domain.exception.mail.MailDeliveryException;
import com.fmuiapps.axon.integrations.domain.model.mail.MailMessage;

public interface MailPort {

    /**
     * Consegna il messaggio all'adapter di invio.
     *
     * @throws MailDeliveryException se l'invio fallisce
     */
    void send(MailMessage message);
}
