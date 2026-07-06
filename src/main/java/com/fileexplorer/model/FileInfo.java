package com.fileexplorer.model;

import java.time.LocalDateTime;


public class FileInfo {


private String name;
private String size;
private String type;
private LocalDateTime modified;

public FileInfo(
String name,
String size,
String type,
LocalDateTime modified){

this.name=name;
this.size=size;
this.type=type;
this.modified=modified;

}

public String getName(){
return name;
}
public String getSize(){
return size;
}
public String getType(){
return type;
}
public LocalDateTime getModified(){
return modified;
}


}