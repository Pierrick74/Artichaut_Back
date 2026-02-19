package com.hotelArtichaut.back.adapter.in.web;

import com.hotelArtichaut.back.domain.model.Promocode;
import com.hotelArtichaut.back.domain.port.in.PromocodeCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.PromocodeQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promocodes")
@RequiredArgsConstructor
public class PromocodeRestAdapter {

    private final PromocodeCommandUseCase promocodeCommandUseCase;
    private final PromocodeQueryUseCase promocodeQueryUseCase;

    @PostMapping
    public ResponseEntity<PromocodeResponse> create(@RequestBody PromocodeRequest request) {
        Promocode promocode = Promocode.builder()
                .name(request.getName())
                .reduction(request.getReduction())
                .beginDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();
        Promocode saved = promocodeCommandUseCase.save(promocode);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PromocodeResponse> update(@PathVariable int id, @RequestBody PromocodeRequest request) {
        Promocode promocode = Promocode.builder()
                .name(request.getName())
                .reduction(request.getReduction())
                .beginDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();
        Promocode updated = promocodeCommandUseCase.update(id, promocode);
        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        promocodeCommandUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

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

    @GetMapping
    public ResponseEntity<List<PromocodeResponse>> getAll() {
        List<PromocodeResponse> responses = promocodeQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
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