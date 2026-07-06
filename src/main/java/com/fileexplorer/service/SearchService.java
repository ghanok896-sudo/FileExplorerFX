package com.fileexplorer.service;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;
import java.nio.file.attribute.BasicFileAttributes;

public class SearchService {

    public List<Path> search(
            Path root,
            String keyword)
            throws Exception {

        List<Path> result =
                new ArrayList<>();

        if(root == null || keyword == null 
                || keyword.trim().isEmpty()){

            return result;

        }

        String searchText =
                keyword.toLowerCase();

        Files.walkFileTree(
                root,
                new SimpleFileVisitor<Path>() {

            @Override
            public FileVisitResult visitFile(
                    Path file,
                    BasicFileAttributes attrs)
                    throws IOException {

                try{

                    String name =
                            file.getFileName()
                            .toString()
                            .toLowerCase();

                    if(name.contains(searchText)){
                        result.add(file);
                    }
                }
                catch(Exception e){

                    // ignore file errors
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(
                    Path file,
                    IOException exc)
                    throws IOException {

                // ignore access denied folders
                return FileVisitResult.SKIP_SUBTREE;
            }
        });
        return result;
    }
}