package com.fmuiapps.axon.integrations.domain.exception.mail;

public class MailDeliveryException extends RuntimeException {
    public MailDeliveryException(Exception e) {
        super(e);
    }
}
