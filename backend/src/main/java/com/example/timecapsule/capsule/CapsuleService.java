package com.example.timecapsule.capsule;

import java.time.Clock;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CapsuleService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "id");

    private final CapsuleRepository repository;
    private final Clock clock;

    public CapsuleService(CapsuleRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Ignores any requested sort: ordering by message would leak what sealed capsules say. */
    public Page<CapsuleResponse> list(Pageable pageable) {
        Instant now = clock.instant();
        return repository.findAll(PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), NEWEST_FIRST))
                .map(capsule -> CapsuleResponse.from(capsule, now));
    }

    public CapsuleResponse get(Long id) {
        return CapsuleResponse.from(find(id), clock.instant());
    }

    @Transactional
    public CapsuleResponse seal(CapsuleRequest request) {
        Instant now = clock.instant();
        Capsule capsule = new Capsule(request.title(), request.message(), request.opensAt(), now);
        return CapsuleResponse.from(repository.save(capsule), now);
    }

    @Transactional
    public CapsuleResponse addHeart(Long id) {
        Instant now = clock.instant();
        boolean added = repository.addHeart(id, now) == 1;
        Capsule capsule = find(id);
        if (!added) {
            throw new CapsuleSealedException(id);
        }
        return CapsuleResponse.from(capsule, now);
    }

    private Capsule find(Long id) {
        return repository.findById(id).orElseThrow(() -> new CapsuleNotFoundException(id));
    }
}
