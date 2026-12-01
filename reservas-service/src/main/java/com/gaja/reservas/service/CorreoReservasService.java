package com.gaja.reservas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** Envía correo cuando Render tiene una cuenta SMTP configurada. Las alertas internas no dependen del SMTP. */
@Service
public class CorreoReservasService {

    private static final Logger log = LoggerFactory.getLogger(CorreoReservasService.class);

    private final ObjectProvider<JavaMailSender> senderProvider;

    @Value("${spring.mail.host:}")
    private String smtpHost;

    @Value("${gaja.mail.from:}")
    private String from;

    public CorreoReservasService(ObjectProvider<JavaMailSender> senderProvider) {
        this.senderProvider = senderProvider;
    }

    public boolean enviar(String destinatario, String asunto, String contenido) {
        if (!StringUtils.hasText(destinatario) || !StringUtils.hasText(smtpHost)
                || !StringUtils.hasText(from)) {
            log.warn("No se envió el correo; configura SMTP_HOST y SMTP_FROM en el entorno.");
            return false;
        }

        JavaMailSender sender = senderProvider.getIfAvailable();
        if (sender == null) {
            log.warn("No hay un servicio SMTP disponible; se conserva la alerta dentro de la app.");
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(destinatario.trim());
            message.setSubject(asunto);
            message.setText(contenido);
            sender.send(message);
            return true;
        } catch (RuntimeException exception) {
            log.error("No se pudo enviar el correo de reservas a {}", destinatario, exception);
            return false;
        }
    }
}
