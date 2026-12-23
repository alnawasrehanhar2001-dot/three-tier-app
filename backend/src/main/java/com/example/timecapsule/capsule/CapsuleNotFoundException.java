package com.example.timecapsule.capsule;

public class CapsuleNotFoundException extends RuntimeException {

    public CapsuleNotFoundException(Long id) {
        super("Capsule " + id + " not found");
    }
}
