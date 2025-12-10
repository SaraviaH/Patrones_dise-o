// src/main/java/com/dijkstra/exception/ResourceNotFoundException.java
package com.dijkstra.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
