package com.stash.Stash_Backend.common.exception;

public class SnippetNotFoundException extends RuntimeException {

    public SnippetNotFoundException(String message) {
        super(message);
    }
}