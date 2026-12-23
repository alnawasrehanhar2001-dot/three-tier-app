package com.example.taskapp.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** {@code completed} may be omitted, in which case it is treated as false. */
public record TaskRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        Boolean completed) {

    boolean isCompleted() {
        return Boolean.TRUE.equals(completed);
    }
}
