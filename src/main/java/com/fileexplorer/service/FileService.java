package com.fileexplorer.service;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;

public class FileService {

    // CREATE FILE
    public void createFile(Path path) throws IOException {
        if (Files.exists(path)) {
            throw new FileAlreadyExistsException("File already exists: " + path);
        }
        Files.createFile(path);
    }

    // CREATE FOLDER
    public void createFolder(Path path) throws IOException {
        if (Files.exists(path)) {
            throw new FileAlreadyExistsException("Folder already exists: " + path);
        }
        Files.createDirectory(path);
    }

    // RENAME
    public void rename(Path oldPath, Path newPath) throws IOException {
        Files.move(oldPath, newPath, StandardCopyOption.REPLACE_EXISTING);
    }

    // =========================
    // CUT & PASTE (MOVE LOGIC)
    // =========================

    // CUT = NO FILE OPERATION (handled by controller via clipboard)
    // So we intentionally do NOT implement cut() here

    // PASTE (MOVE / CUT-PASTE FINAL ACTION)
    public void pasteCut(Path source, Path target) throws IOException {

        if (!Files.exists(source)) {
            throw new NoSuchFileException("Source not found: " + source);
        }

        Files.move(
                source,
                target,
                StandardCopyOption.REPLACE_EXISTING
        );
    }

    // =========================
    // COPY & PASTE
    // =========================

    public void copyPaste(Path source, Path target) throws IOException {

        if (!Files.exists(source)) {
            throw new NoSuchFileException("Source not found: " + source);
        }

        if (Files.isDirectory(source)) {
            copyFolder(source, target);
        } else {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // COPY FOLDER (RECURSIVE)
    public void copyFolder(Path source, Path target) throws IOException {

        Files.walkFileTree(source, new SimpleFileVisitor<>() {

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs)
                    throws IOException {

                Path newDir = target.resolve(source.relativize(dir));
                Files.createDirectories(newDir);

                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    throws IOException {

                Path newFile = target.resolve(source.relativize(file));
                Files.copy(file, newFile, StandardCopyOption.REPLACE_EXISTING);

                return FileVisitResult.CONTINUE;
            }
        });
    }

    // DELETE (FILE OR FOLDER)
    public void delete(Path path) throws IOException {

        if (!Files.exists(path)) {
            throw new NoSuchFileException("File not found: " + path);
        }

        if (Files.isDirectory(path)) {

            Files.walk(path)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException e) {
                            throw new RuntimeException("Delete failed: " + p, e);
                        }
                    });

        } else {
            Files.deleteIfExists(path);
        }
    }
}