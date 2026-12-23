package com.example.timecapsule.capsule;

import java.time.Instant;

/** {@code message} is null while the capsule is sealed, so it never leaves the server early. */
public record CapsuleResponse(Long id, String title, String message, boolean sealed,
        Instant opensAt, Instant createdAt, long hearts) {

    static CapsuleResponse from(Capsule capsule, Instant now) {
        boolean sealed = capsule.isSealedAt(now);
        return new CapsuleResponse(capsule.getId(), capsule.getTitle(),
                sealed ? null : capsule.getMessage(), sealed,
                capsule.getOpensAt(), capsule.getCreatedAt(), capsule.getHearts());
    }
}
