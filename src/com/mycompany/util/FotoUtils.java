package com.mycompany.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class FotoUtils {

    public static String fotoABase64(String rutaFoto) throws IOException {
        byte[] fileContent = Files.readAllBytes(Path.of(rutaFoto));
        return Base64.getEncoder().encodeToString(fileContent);
    }

    public static void base64AFoto(String base64, String rutaDestino) throws IOException {
        byte[] decodedBytes = Base64.getDecoder().decode(base64);
        Files.write(Path.of(rutaDestino), decodedBytes);
    }

    public static boolean esFotoValida(String rutaFoto) {
        try {
            Path path = Path.of(rutaFoto);
            if (!Files.exists(path))
                return false;

            String extension = getExtension(rutaFoto).toLowerCase();
            return extension.matches("jpg|jpeg|png|gif|bmp");
        } catch (Exception e) {
            return false;
        }
    }

    public static String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return (lastDot > 0) ? filename.substring(lastDot + 1) : "";
    }
}
