package com.example.timecapsule.capsule;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Capsules can be sealed and read, but never edited or deleted. */
@RestController
@RequestMapping("/api/capsules")
public class CapsuleController {

    private final CapsuleService service;

    public CapsuleController(CapsuleService service) {
        this.service = service;
    }

    @GetMapping
    public PagedModel<CapsuleResponse> list(@PageableDefault(size = 12) Pageable pageable) {
        return new PagedModel<>(service.list(pageable));
    }

    @GetMapping("/{id}")
    public CapsuleResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<CapsuleResponse> seal(@Valid @RequestBody CapsuleRequest request) {
        CapsuleResponse sealed = service.seal(request);
        return ResponseEntity.created(URI.create("/api/capsules/" + sealed.id())).body(sealed);
    }

    @PostMapping("/{id}/hearts")
    public CapsuleResponse addHeart(@PathVariable Long id) {
        return service.addHeart(id);
    }
}
