package com.hotelArtichaut.back.adapter.in.web;

import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.port.in.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor

public class RoomRestAdapter {
    private final RoomCommandUseCase roomCommandUseCase;
    private final RoomQueryUseCase roomQueryUseCase;

    @PostMapping
    public ResponseEntity<RoomResponse> create(@RequestBody RoomRequest request) {
        CreateRoomCommand command = new CreateRoomCommand(
                request.getRoomNumber(),
                request.getIdRoom(),
                request.getIdType()
        );
        Room room = roomCommandUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(room));
    }





}
