package com.example.ecommerce.messages.services;

import com.example.ecommerce.messages.exceptions.EmailSenderException;
import com.example.ecommerce.messages.interface_.MessageSender;
import com.example.ecommerce.messages.structure.EmailMessageData;
import com.example.ecommerce.messages.utils.EmailApplicationProperties;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResendMessageSenderImpl implements MessageSender<EmailMessageData> {
    private final EmailApplicationProperties properties;


    public CreateEmailOptions getEmailOptions(String to, String text, String subject){
        return
               CreateEmailOptions.builder()
                .from(properties.getFrom())
                .to(to)
                .text(text)
                .subject(subject)
                .build();
    }
    @Override
    public void sendOrderCompletedMessage(EmailMessageData messageData) {
        Resend resend = new Resend(properties.getApiKey());

        CreateEmailOptions options = getEmailOptions(messageData.getTo(), messageData.getText(), messageData.getSubject());

            try {
                log.info("Sending order completed email. To={}, Subject={}",
                        messageData.getTo(),
                        messageData.getSubject());

                CreateEmailResponse response = resend.emails().send(options);

                log.info("Order completed email sent successfully. To={}, EmailId={}",
                        messageData.getTo(),
                        response.getId());

            } catch (ResendException e) {
                log.error("Failed to send order completed email. To={}, Subject={}, Error={}",
                        messageData.getTo(),
                        messageData.getSubject(),
                        e.getMessage(),
                        e);

                throw new EmailSenderException("Failed to send order completed email", e);
            }
        }




    @Override
    public void sendResetPasswordMessage(EmailMessageData messageData) {
        Resend resend = new Resend(properties.getApiKey());

        CreateEmailOptions options = getEmailOptions(messageData.getTo(), messageData.getText(), messageData.getSubject());

        try {
            log.info("Sending reset password  email. To={}, Subject={}",
                    messageData.getTo(),
                    messageData.getSubject());

            CreateEmailResponse response = resend.emails().send(options);

            log.info("Reset password email sent successfully. To={}, EmailId={}",
                    messageData.getTo(),
                    response.getId());

        } catch (ResendException e) {
            log.error("Failed to send reset password email. To={}, Subject={}, Error={}",
                    messageData.getTo(),
                    messageData.getSubject(),
                    e.getMessage(),
                    e);

            throw new EmailSenderException("Failed to send reset password email", e);
        }


    }
}
