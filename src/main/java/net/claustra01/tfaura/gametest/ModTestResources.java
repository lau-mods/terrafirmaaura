package net.claustra01.tfaura.gametest;

import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

final class ModTestResources {
    private ModTestResources() {
    }

    static Path root(String modId) {
        final IModFileInfo info = ModList.get().getModFileById(modId);
        return info == null ? null : info.getFile().getSecureJar().getRootPath();
    }

    static Path find(String modId, String path) {
        final Path root = root(modId);
        if (root == null) {
            return null;
        }
        final Path file = root.resolve(path);
        return Files.exists(file) ? file : null;
    }

    static List<String> list(String modId, String directory) {
        final Path root = root(modId);
        if (root == null) {
            return List.of();
        }
        final Path base = root.resolve(directory);
        if (!Files.isDirectory(base)) {
            return List.of();
        }
        try (Stream<Path> paths = Files.walk(base)) {
            return paths.filter(Files::isRegularFile)
                .map(path -> base.relativize(path).toString().replace('\\', '/'))
                .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not list " + modId + " resources: " + directory, e);
        }
    }

    static String read(String modId, String path) {
        final Path file = find(modId, path);
        if (file == null) {
            throw new IllegalStateException("Missing " + modId + " resource: " + path);
        }
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + modId + " resource: " + path, e);
        }
    }
}
