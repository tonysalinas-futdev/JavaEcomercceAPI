package com.example.ecommerce.messages.handlers;


import com.example.ecommerce.auth.events.ResetPasswordProcessRequestedEvent;
import com.example.ecommerce.messages.interface_.MessageSender;
import com.example.ecommerce.messages.structure.EmailMessageData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HandleResetPasswordProcessRequest {
    private final MessageSender<EmailMessageData> sender;


    @Value("${app.reset-password-url}")
    private String baseUrl;

    @EventListener
    public void handle(ResetPasswordProcessRequestedEvent event){
        String resetUrl= baseUrl + event.token();
        String text = "Click the link below to reset your password.\n" + resetUrl;
        sender.sendResetPasswordMessage(new EmailMessageData(event.email(),"Password Reset",text));

    }

}
