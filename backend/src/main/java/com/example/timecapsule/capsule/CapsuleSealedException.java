package com.example.timecapsule.capsule;

public class CapsuleSealedException extends RuntimeException {

    public CapsuleSealedException(Long id) {
        super("Capsule " + id + " is still sealed");
    }
}
