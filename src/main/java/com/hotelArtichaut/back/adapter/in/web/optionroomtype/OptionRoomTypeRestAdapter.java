package com.hotelArtichaut.back.adapter.in.web.optionroomtype;

import com.hotelArtichaut.back.domain.model.OptionRoomType;
import com.hotelArtichaut.back.domain.port.in.optionroomtype.OptionRoomTypeCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.optionroomtype.OptionRoomTypeQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/option-room-types")
@RequiredArgsConstructor
public class OptionRoomTypeRestAdapter {

    private final OptionRoomTypeCommandUseCase optionRoomTypeCommandUseCase;
    private final OptionRoomTypeQueryUseCase optionRoomTypeQueryUseCase;

    @PostMapping
    public ResponseEntity<OptionRoomTypeResponse> create(@RequestBody OptionRoomTypeRequest request) {
        OptionRoomType created = optionRoomTypeCommandUseCase.create(request.getIdType(), request.getIdOption());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        optionRoomTypeCommandUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<OptionRoomTypeResponse>> getAll() {
        List<OptionRoomTypeResponse> responses = optionRoomTypeQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OptionRoomTypeResponse> getById(@PathVariable int id) {
        return ResponseEntity.ok(toResponse(optionRoomTypeQueryUseCase.getById(id)));
    }

    @GetMapping("/room-type/{idType}")
    public ResponseEntity<List<OptionRoomTypeResponse>> getByRoomType(@PathVariable int idType) {
        List<OptionRoomTypeResponse> responses = optionRoomTypeQueryUseCase.getByRoomType(idType).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/option/{idOption}")
    public ResponseEntity<List<OptionRoomTypeResponse>> getByOption(@PathVariable int idOption) {
        List<OptionRoomTypeResponse> responses = optionRoomTypeQueryUseCase.getByOption(idOption).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    private OptionRoomTypeResponse toResponse(OptionRoomType domain) {
        return new OptionRoomTypeResponse(domain.getId(), domain.getIdType(), domain.getIdOption());
    }
}