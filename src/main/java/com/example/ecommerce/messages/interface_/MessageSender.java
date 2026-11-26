package com.example.ecommerce.messages.interface_;

public interface MessageSender<T> {

  public void sendOrderCompletedMessage(T messageData);

  public void sendResetPasswordMessage(T messageData);
}
