package com.mcmovilcare.catalogo;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Component;

@Component
public class ClaveSegura {

    private static final int ITERACIONES = 600_000;

    private final SecureRandom azar = new SecureRandom();

    public String codificar(String clave) {

        byte[] sal = new byte[16];
        azar.nextBytes(sal);

        return Base64.getEncoder().encodeToString(sal)
                + ":"
                + Base64.getEncoder().encodeToString(
                        calcular(clave, sal));
    }

    public boolean verificar(String clave, String almacenada) {

        if (clave == null || almacenada == null) {
            return false;
        }

        try {
            String[] partes = almacenada.split(":");

            if (partes.length != 2) {
                return false;
            }

            byte[] sal = Base64.getDecoder().decode(partes[0]);
            byte[] esperada = Base64.getDecoder().decode(partes[1]);

            return MessageDigest.isEqual(
                    esperada,
                    calcular(clave, sal));

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] calcular(String clave, byte[] sal) {

        var spec = new PBEKeySpec(
                clave.toCharArray(),
                sal,
                ITERACIONES,
                256);

        try {
            return SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Error al proteger la clave", e);

        } finally {
            spec.clearPassword();
        }
    }
}