package ru.ssau.todo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.RoomStatus;
import ru.ssau.todo.entity.dto.RoomDto;
import ru.ssau.todo.exception.NotFoundRoomException;
import ru.ssau.todo.service.RoomService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/rooms")
public class RoomController {
    @Autowired
    private RoomService roomService;

    @GetMapping
    public ResponseEntity<List<RoomDto>> getAllRooms(){
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRoom(@PathVariable long id){
        try {
            roomService.getRoom(id);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(roomService.getRoom(id));
    }

    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody RoomDto dto, Authentication auth){
        RoomDto room;
        try {
            room = roomService.create(dto, auth);
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(room);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateRoom(@PathVariable long id, @RequestBody RoomDto dto, Authentication auth){
        try {
            roomService.update(dto, auth, id);
        }catch (NotFoundRoomException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
        return ResponseEntity.ok(null);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRoom(@PathVariable long id, Authentication auth){
        try {
            roomService.delete(id, auth);
        }catch (NotFoundRoomException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> changeStatus(@PathVariable Long id, @RequestParam RoomStatus status, Authentication auth){
        try {
            roomService.changeStatus(id, status, auth);
        }catch (NotFoundRoomException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<RoomDto>> searchRooms(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return ResponseEntity.ok(roomService.searchRooms(city, minPrice, maxPrice));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<?> getRoomsByOwner(@PathVariable long ownerId) {
        try {
            roomService.getRoomsByOwnerId(ownerId);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.ok(roomService.getRoomsByOwnerId(ownerId));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<RoomDto>> getMyRooms() {
        return ResponseEntity.ok(roomService.getMyRooms());
    }
}


