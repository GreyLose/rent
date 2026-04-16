package ru.ssau.todo.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import ru.ssau.todo.entity.RoomStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class RoomDto {

    private long id;
    private String name;
    private String description;
    private String address;
    private String city;
    private BigDecimal price;
    private BigDecimal area;
    private List<String> amenities;
    private List<String> photos;
    private RoomStatus status;
    private long ownerId;
    private double rating;

}
