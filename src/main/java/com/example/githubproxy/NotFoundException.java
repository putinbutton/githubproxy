package com.example.githubproxy;

public class NotFoundException  extends RuntimeException{
    NotFoundException(String username) {
        super("Github user '%s' was not found".formatted(username));
    }
}
