package com.mcmovilcare.catalogo;

import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.stereotype.Component;

@Component
public class CodigoRecuperacion {

    private final SecureRandom azar = new SecureRandom();

    public String generar() {

        byte[] bytes = new byte[24];
        azar.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}