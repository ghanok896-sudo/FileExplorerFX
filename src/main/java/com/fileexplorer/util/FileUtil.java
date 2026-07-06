package com.fileexplorer.util;
import java.nio.file.*;
import java.io.IOException;

public class FileUtil {

public static String size(Path path)
throws IOException{

if(Files.isDirectory(path))

return "Folder";

return Files.size(path)+" bytes";
}

public static String type(Path path)
{
    if(Files.isDirectory(path))

     return "Folder";


     String name =path.getFileName().toString();

        if(name.contains("."))

        return name.substring(
                        name.lastIndexOf(".")+1);
         return "File";
 }
}