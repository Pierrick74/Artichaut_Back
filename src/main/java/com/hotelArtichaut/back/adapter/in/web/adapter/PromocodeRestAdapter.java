package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.promocode.PromocodeRequest;
import com.hotelArtichaut.back.adapter.in.web.promocode.PromocodeResponse;
import com.hotelArtichaut.back.domain.model.Promocode;
import com.hotelArtichaut.back.domain.port.in.promocode.PromocodeCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.promocode.PromocodeQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promocodes")
@RequiredArgsConstructor
public class PromocodeRestAdapter {

    private final PromocodeCommandUseCase promocodeCommandUseCase;
    private final PromocodeQueryUseCase promocodeQueryUseCase;

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<PromocodeResponse> create(@RequestBody PromocodeRequest request) {
        Promocode promocode = new Promocode(
                0,
                request.getName(),
                request.getReduction(),
                request.getStartDate(),
                request.getEndDate()
        );
        Promocode saved = promocodeCommandUseCase.save(promocode);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<List<PromocodeResponse>> getAll() {
        List<PromocodeResponse> responses = promocodeQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<PromocodeResponse> update(@PathVariable int id, @RequestBody PromocodeRequest request) {
        Promocode promocode = new Promocode(
                0,
                request.getName(),
                request.getReduction(),
                request.getStartDate(),
                request.getEndDate()
        );
        Promocode updated = promocodeCommandUseCase.update(id, promocode);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        promocodeCommandUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<PromocodeResponse> getById(@PathVariable int id) {
        Promocode promocode = promocodeQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(promocode));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<PromocodeResponse> getByName(@PathVariable String name) {
        Promocode promocode = promocodeQueryUseCase.getByName(name);
        return ResponseEntity.ok(toResponse(promocode));
    }

    private PromocodeResponse toResponse(Promocode promocode) {
        return new PromocodeResponse(
                promocode.getId(),
                promocode.getName(),
                promocode.getReduction(),
                promocode.getBeginDate(),
                promocode.getEndDate()
        );
    }
}