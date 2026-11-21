package com.fintrack.security;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

public final class KeyMaterialGenerator {
    private KeyMaterialGenerator() {}
    public static void main(String[] args) throws Exception {
        Path directory = Path.of(args.length == 0 ? ".secrets" : args[0]);
        Files.createDirectories(directory);
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();
        write(directory.resolve("jwt-private.pem"), "PRIVATE KEY", pair.getPrivate().getEncoded());
        write(directory.resolve("jwt-public.pem"), "PUBLIC KEY", pair.getPublic().getEncoded());
    }
    private static void write(Path path, String label, byte[] bytes) throws Exception {
        String encoded = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(bytes);
        Files.writeString(path, "-----BEGIN " + label + "-----\n" + encoded + "\n-----END " + label + "-----\n");
    }
}
