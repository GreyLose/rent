package ru.ssau.todo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.ssau.todo.entity.*;
import ru.ssau.todo.entity.dto.RoomDto;
import ru.ssau.todo.exception.NotFoundRoomException;
import ru.ssau.todo.repository.PhotoRepository;
import ru.ssau.todo.repository.RoomRepository;
import ru.ssau.todo.repository.UserRepository;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PhotoRepository photoRepository;

    public List<RoomDto> getAllRooms(){
        return roomRepository.findAll().stream().map(this::toDto).toList();
    }

    public RoomDto getRoom(long id){
        Optional<Room> roomOpt = roomRepository.findById(id);
        if(roomOpt.isEmpty()) throw new NotFoundRoomException();

        return toDto(roomOpt.get());
    }

    public RoomDto create(RoomDto dto, Authentication auth){
         User owner = (User) auth.getPrincipal();
         Room room = new Room();
         room.setName(dto.getName());
         room.setDescription(dto.getDescription());
         room.setAddress(dto.getAddress());
         room.setCity(dto.getCity());
         room.setPrice(dto.getPrice());
         room.setArea(dto.getArea());
         room.setAmenities(dto.getAmenities() != null ? new ArrayList<>(dto.getAmenities()) : new ArrayList<>());
         room.setPhotos(dto.getPhotos() != null ? new ArrayList<>(dto.getPhotos()) : new ArrayList<>());
         room.setStatus(RoomStatus.ACTIVE);
         room.setOwner(owner);

         return toDto(roomRepository.save(room));

    }

    public void update(RoomDto dto, Authentication auth, long id){
        User user = (User) auth.getPrincipal();
        Optional<Room> roomOptional = roomRepository.findById(id);

        if(roomOptional.isEmpty()) throw new NotFoundRoomException();
        Room room = roomOptional.get();

        if(room.getOwner().getId() != user.getId())
            throw new RuntimeException("Access denied");

        room.setName(dto.getName());
        room.setDescription(dto.getDescription());
        room.setCity(dto.getCity());
        room.setPrice(dto.getPrice());
        room.setArea(dto.getArea());

        if (dto.getAmenities() != null) {
            room.getAmenities().clear();
            room.getAmenities().addAll(dto.getAmenities());
        }
        if (dto.getPhotos() != null) {
            room.getPhotos().clear();
            room.getPhotos().addAll(dto.getPhotos());
        }

        roomRepository.save(room);
    }

    public void changeStatus(long id, RoomStatus newStatus, Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundRoomException());

        boolean isOwner = room.getOwner().getId() == currentUser.getId();
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> "ADMIN".equals(r.getName()));

        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Access denied");
        }

        room.setStatus(newStatus);
        roomRepository.save(room);
    }

    public void delete(long id, Authentication auth){
        User currentUser = (User) auth.getPrincipal();
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundRoomException());

        boolean isOwner = Objects.equals(room.getOwner().getId(), currentUser.getId());
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> "ADMIN".equals(r.getName()));

        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Access denied");
        }

        roomRepository.delete(room);
    }

    public List<RoomDto> searchRooms(String city, BigDecimal minPrice, BigDecimal maxPrice) {
        return roomRepository.findActiveByFilters(city, minPrice, maxPrice)
                .stream().map(this::toDto).toList();
    }

    public List<RoomDto> getRoomsByOwnerId(long id) {
        if(!userRepository.existsById(id)){
            throw new RuntimeException("Owner not found");
        }
        return roomRepository.findByOwnerIdAndStatus(id, RoomStatus.ACTIVE)
                .stream().map(this::toDto).toList();
    }


    private RoomDto toDto(Room room) {
        RoomDto roomDto = new RoomDto();
        roomDto.setId(room.getId());
        roomDto.setName(room.getName());
        roomDto.setCity(room.getCity());
        roomDto.setAddress(room.getAddress());
        roomDto.setOwnerId(room.getOwner().getId());
        roomDto.setPhotos(room.getPhotos());
        roomDto.setPrice(room.getPrice());
        roomDto.setStatus(room.getStatus());
        roomDto.setAmenities(room.getAmenities());
        roomDto.setDescription(room.getDescription());
        roomDto.setArea(room.getArea());

        double rating = 0.0;
        if(room.getReviews() != null && !room.getReviews().isEmpty()){
            rating =room.getReviews().stream().
                    mapToInt(Review::getRating).
                    average().orElse(0.0);
            rating = Math.round(rating * 10.0) / 10.0;
        }
        roomDto.setRating(rating);

        return roomDto;
    }

    public List<RoomDto> getMyRooms() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return roomRepository.findByOwnerId(user.getId()).stream()
                .map(this::toDto).toList();
    }
}
