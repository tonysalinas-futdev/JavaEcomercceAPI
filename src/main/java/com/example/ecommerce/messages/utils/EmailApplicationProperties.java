package com.example.ecommerce.messages.utils;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "email.provider")
public class EmailApplicationProperties {
    private String apiKey;
    private String from;
    private String webHookSecret;
}
