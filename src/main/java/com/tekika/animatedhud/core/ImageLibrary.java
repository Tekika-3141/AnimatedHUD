package com.tekika.animatedhud.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/** フォルダに置かれた画像の一覧。置くだけで選べる。 */
public final class ImageLibrary {
    public static final Set<String> EXTENSIONS = Set.of("png", "jpg", "jpeg", "bmp", "gif", "webp");

    private final Path dir;

    public ImageLibrary(Path dir) { this.dir = dir; }

    public Path dir() { return dir; }

    public List<String> listNames() {
        List<String> out = new ArrayList<>();
        try {
            Files.createDirectories(dir);
            try (Stream<Path> s = Files.list(dir)) {
                s.filter(Files::isRegularFile).forEach(p -> {
                    String n = p.getFileName().toString();
                    int dot = n.lastIndexOf('.');
                    if (dot > 0 && EXTENSIONS.contains(n.substring(dot + 1).toLowerCase(Locale.ROOT))) out.add(n);
                });
            }
        } catch (IOException ignored) {}
        out.sort(String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    public AnimatedImage load(String name) throws IOException {
        Path base = dir.toAbsolutePath().normalize();
        Path target = base.resolve(name).normalize();
        if (!target.startsWith(base)) throw new IOException("path escapes image folder: " + name);
        return ImageLoader.load(target);
    }
}
