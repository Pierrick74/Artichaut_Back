package com.hotelArtichaut.back.adapter.in.web;

import com.hotelArtichaut.back.adapter.in.web.room.RoomRequest;
import com.hotelArtichaut.back.adapter.in.web.room.RoomResponse;
import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.port.in.CreateRoomCommand;
import com.hotelArtichaut.back.domain.port.in.RoomCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.RoomQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomRestAdapter {

    private final RoomCommandUseCase roomCommandUseCase;
    private final RoomQueryUseCase roomQueryUseCase;

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<RoomResponse> create(@RequestBody RoomRequest request) {
        CreateRoomCommand command = new CreateRoomCommand(
                request.getIdType(),
                request.getRoomNumber(),
                request.isAvailable()
        );
        Room room = roomCommandUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(room));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<RoomResponse> update(@PathVariable int id, @RequestBody RoomRequest request) {
        CreateRoomCommand command = new CreateRoomCommand(
                request.getIdType(),
                request.getRoomNumber(),
                request.isAvailable()
        );
        Room room = roomCommandUseCase.update(id, command);
        return ResponseEntity.ok(toResponse(room));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PatchMapping("/{id}")
    public ResponseEntity<RoomResponse> updateAvailability(@PathVariable int id, @RequestParam boolean available) {
        Room room = roomCommandUseCase.updateAvailability(id, available);
        return ResponseEntity.ok(toResponse(room));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PatchMapping("/{id}/type")
    public ResponseEntity<RoomResponse> updateType(@PathVariable int id, @RequestParam int idType) {
        Room room = roomCommandUseCase.updateType(id, idType);
        return ResponseEntity.ok(toResponse(room));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        roomCommandUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAll() {
        List<RoomResponse> responses = roomQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getById(@PathVariable int id) {
        Room room = roomQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(room));
    }

    @GetMapping("/type/{typeId}")
    public ResponseEntity<List<RoomResponse>> getByRoomType(@PathVariable int typeId) {
        List<RoomResponse> responses = roomQueryUseCase.getByRoomType(typeId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getIdRoom(),
                room.getRoomNumber(),
                room.isAvailable(),
                room.getRoomType().getIdType(),
                room.getRoomType().getTypeName(),
                room.getRoomType().getPriceRoom(),
                room.getRoomType().getCapacityRoom(),
                room.getRoomType().getSizeRoom()
        );
    }
}