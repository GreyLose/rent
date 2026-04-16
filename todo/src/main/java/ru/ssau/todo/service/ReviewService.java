package ru.ssau.todo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.ssau.todo.entity.Review;
import ru.ssau.todo.entity.Room;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.ReviewDto;
import ru.ssau.todo.exception.NotFoundReviewException;
import ru.ssau.todo.exception.NotFoundRoomException;
import ru.ssau.todo.repository.ReviewRepository;
import ru.ssau.todo.repository.RoomRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private RoomRepository roomRepository;

    public ReviewDto create(long roomId, ReviewDto dto){
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Optional<Room> roomOpt = roomRepository.findById(roomId);
        if(roomOpt.isEmpty()) throw new NotFoundRoomException();
        Room room = roomOpt.get();

        if(dto.getRating() < 1 || dto.getRating() > 5)
            throw new RuntimeException("Rating from 1 to 5");

        Review review = new Review();
        review.setRoom(room);
        review.setUser(user);
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        review.setCreatedAt(LocalDateTime.now());

        reviewRepository.save(review);
        return toDto(review);

    }

    public List<ReviewDto> getReviewsByRoomId(long roomId){
        return reviewRepository.findByRoomId(roomId).stream()
                .map(this::toDto).toList();
    }

    private ReviewDto toDto(Review review){
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setRoomId(review.getRoom().getId());
        dto.setUserId(review.getUser().getId());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt());
        return dto;
    }
}
