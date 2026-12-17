package com.hit.util;

import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/** Local file storage for tender and bid documents (mock object store). */
public final class Store {
    private Store() { }

    public static Path root() {
        String configured = Config.get("app.uploadDir");
        Path dir = (configured == null || configured.isBlank())
                ? Paths.get(System.getProperty("java.io.tmpdir"), "tendernova-uploads")
                : Paths.get(configured);
        try { Files.createDirectories(dir); } catch (IOException e) { throw new DataException(e); }
        return dir;
    }

    public static String save(Part part, String prefix) throws IOException {
        String original = part.getSubmittedFileName();
        if (original == null || original.isBlank()) return null;
        String safeName = Paths.get(original).getFileName().toString();
        String ext = "";
        int dot = safeName.lastIndexOf('.');
        if (dot >= 0) ext = safeName.substring(dot).toLowerCase();
        String stored = prefix + "-" + UUID.randomUUID().toString().replace("-", "") + ext;
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, root().resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        }
        return stored;
    }

    public static Path resolve(String storedName) {
        if (storedName == null || storedName.isBlank()) return null;
        String safe = Paths.get(storedName).getFileName().toString();
        return root().resolve(safe);
    }

    public static long size(Part part) { return part.getSize(); }
}