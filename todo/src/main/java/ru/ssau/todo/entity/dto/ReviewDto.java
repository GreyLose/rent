package ru.ssau.todo.entity.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class ReviewDto {
    private long id;
    private long roomId;
    private long userId;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}
