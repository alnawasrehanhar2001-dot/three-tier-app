package com.example.timecapsule.capsule;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface CapsuleRepository extends JpaRepository<Capsule, Long> {

    /**
     * Adds one heart if the capsule is open, and returns the number of rows changed.
     * MySQL does the addition, so hearts sent to different replicas at once all count.
     */
    @Modifying
    @Query("update Capsule c set c.hearts = c.hearts + 1 where c.id = :id and c.opensAt <= :now")
    int addHeart(Long id, Instant now);
}
