package com.hotelArtichaut.back.adapter.in.web;

import com.hotelArtichaut.back.adapter.in.web.option.OptionResponse;
import com.hotelArtichaut.back.domain.model.RoomType;
import com.hotelArtichaut.back.domain.port.in.CreateRoomTypeCommand;
import com.hotelArtichaut.back.domain.port.in.RoomTypeCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.RoomTypeQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-types")
@RequiredArgsConstructor
public class RoomTypeRestAdapter {

    private final RoomTypeCommandUseCase roomTypeCommandUseCase;
    private final RoomTypeQueryUseCase roomTypeQueryUseCase;


    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<RoomTypeResponse> create(@RequestBody RoomTypeRequest request) {
        CreateRoomTypeCommand command = new CreateRoomTypeCommand(
                request.getTypeName(),
                request.getPriceRoom(),
                request.getCapacityRoom(),
                request.getSizeRoom(),
                request.getImageUrl()
        );

        RoomType roomType = roomTypeCommandUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(roomType));
    }


    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<RoomTypeResponse> update(@PathVariable int id, @RequestBody RoomTypeRequest request) {
        CreateRoomTypeCommand command = new CreateRoomTypeCommand(
                request.getTypeName(),
                request.getPriceRoom(),
                request.getCapacityRoom(),
                request.getSizeRoom(),
                request.getImageUrl()
        );

        RoomType roomType = roomTypeCommandUseCase.update(id, command);
        return ResponseEntity.ok(toResponse(roomType));
    }


    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        roomTypeCommandUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping
    public ResponseEntity<List<RoomTypeResponse>> getAll() {
        List<RoomTypeResponse> responses = roomTypeQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }


    @GetMapping("/{id}")
    public ResponseEntity<RoomTypeResponse> getById(@PathVariable int id) {
        RoomType roomType = roomTypeQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(roomType));
    }

    private RoomTypeResponse toResponse(RoomType roomType) {
        List<OptionResponse> optionResponses = roomType.getOptions().stream()
                .map(o -> new OptionResponse(o.getId(), o.getPriceOption(), o.getNameOption(), o.getPriceMode().name(), o.getDescription(), o.getImageUrl()))
                .toList();
        return new RoomTypeResponse(
                roomType.getIdType(),
                roomType.getTypeName(),
                roomType.getPriceRoom(),
                roomType.getCapacityRoom(),
                roomType.getSizeRoom(),
                roomType.getImageUrl(),
                optionResponses
        );
    }
}