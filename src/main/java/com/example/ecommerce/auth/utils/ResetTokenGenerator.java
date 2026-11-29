package com.example.ecommerce.auth.utils;

import java.util.Base64;

public class ResetTokenGenerator {

    public static String generate(){
        byte[] bytes = new byte[32];
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
