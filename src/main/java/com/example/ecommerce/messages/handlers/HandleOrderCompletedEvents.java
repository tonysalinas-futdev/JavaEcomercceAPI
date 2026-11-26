package com.example.ecommerce.messages.handlers;

import com.example.ecommerce.messages.interface_.MessageSender;
import com.example.ecommerce.messages.structure.EmailMessageData;
import com.example.ecommerce.order.events.OrderCompletedEvent;
import com.example.ecommerce.users.models.User;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HandleOrderCompletedEvents {
  private final MessageSender<EmailMessageData> sender;

  @EventListener
  public void sendEmailToUser(OrderCompletedEvent event) {
    User user = event.getOrder().getUser();
    String text = "Your payment has been completed, your order will be delivered in a few days";

    EmailMessageData data =
        EmailMessageData.builder()
            .to(user.getEmail())
            .subject("Payment Completed")
            .text(text)
            .build();

    sender.sendOrderCompletedMessage(data);
  }
}
