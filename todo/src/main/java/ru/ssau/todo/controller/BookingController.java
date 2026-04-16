package ru.ssau.todo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.dto.BookingDto;
import ru.ssau.todo.exception.IncorrectDataException;
import ru.ssau.todo.exception.LittleTimeException;
import ru.ssau.todo.exception.NotFoundBookingException;
import ru.ssau.todo.exception.NotFoundRoomException;
import ru.ssau.todo.service.BookingService;

import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookings(@PathVariable long id){
        try {
            bookingService.getById(id);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(bookingService.getById(id));
    }

    @PostMapping("/rooms/{roomId}")
    public ResponseEntity<?> create(@PathVariable long roomId, @RequestBody BookingDto dto){
        BookingDto bookingDto;
        try {
            bookingDto = bookingService.create(roomId, dto);
        }catch (NotFoundRoomException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (IncorrectDataException | LittleTimeException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingDto);
    }

    @GetMapping("/my")
    public ResponseEntity<List<BookingDto>> getMyBookings(){
        return ResponseEntity.ok(bookingService.getMyBookings());
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<String> cancel(@PathVariable long id){
        try {
            bookingService.cancelBooking(id);
        }catch (NotFoundBookingException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
