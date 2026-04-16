package ru.ssau.todo.entity.dto;

import lombok.Getter;
import lombok.Setter;
import ru.ssau.todo.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class BookingDto {
    private Long id;
    private Long roomId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalPrice;
    private BookingStatus status;
}
