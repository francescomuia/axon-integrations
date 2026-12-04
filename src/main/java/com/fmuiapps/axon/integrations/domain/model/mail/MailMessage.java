package com.fmuiapps.axon.integrations.domain.model.mail;

public record MailMessage(
    String recipient,
    String subject,
    String text
) {}
