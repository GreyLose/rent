package ru.ssau.todo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ssau.todo.entity.dto.ReviewDto;
import ru.ssau.todo.exception.NotFoundReviewException;
import ru.ssau.todo.exception.NotFoundRoomException;
import ru.ssau.todo.service.ReviewService;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {
    @Autowired
    private ReviewService reviewService;

    @PostMapping("/rooms/{roomId}")
    public ResponseEntity<?> create(@PathVariable long roomId, @RequestBody ReviewDto dto){
        ReviewDto reviewDto;
        try {
            reviewDto = reviewService.create(roomId, dto);
        }catch (NotFoundRoomException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewDto);
    }

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<List<ReviewDto>> getReviewsByRoomId(@PathVariable long roomId){
        return ResponseEntity.ok(reviewService.getReviewsByRoomId(roomId));
    }

//    @DeleteMapping("/{id}")
//    public ResponseEntity<String> deleteReview(@PathVariable long id){
//        try {
//            reviewService.deleteReview(id);
//        }catch (NotFoundReviewException e){
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
//        }
//        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
//    }
}
