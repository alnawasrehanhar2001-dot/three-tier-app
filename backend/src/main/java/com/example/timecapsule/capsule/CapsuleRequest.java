package com.example.timecapsule.capsule;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.time.Instant;

public record CapsuleRequest(
        @NotBlank(message = "Give your capsule a title")
        @Size(max = 200, message = "The title can have at most 200 characters")
        String title,

        @NotBlank(message = "Write a message to put inside")
        @Size(max = 10_000, message = "The message can have at most 10,000 characters")
        String message,

        @NotNull(message = "Choose when the capsule opens")
        @Future(message = "The opening time must be in the future")
        Instant opensAt) {

    private static final Duration LONGEST_WAIT = Duration.ofDays(36_525);

    @AssertTrue(message = "The capsule must open within 100 years")
    public boolean isOpeningWithinRange() {
        return opensAt == null || opensAt.isBefore(Instant.now().plus(LONGEST_WAIT));
    }
}
