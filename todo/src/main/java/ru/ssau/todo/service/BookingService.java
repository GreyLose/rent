package ru.ssau.todo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.ssau.todo.entity.Booking;
import ru.ssau.todo.entity.BookingStatus;
import ru.ssau.todo.entity.Room;
import ru.ssau.todo.entity.User;
import ru.ssau.todo.entity.dto.BookingDto;
import ru.ssau.todo.exception.IncorrectDataException;
import ru.ssau.todo.exception.LittleTimeException;
import ru.ssau.todo.exception.NotFoundBookingException;
import ru.ssau.todo.exception.NotFoundRoomException;
import ru.ssau.todo.repository.BookingRepository;
import ru.ssau.todo.repository.RoomRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private RoomRepository roomRepository;

    public BookingDto getById(long id){
        Optional<Booking> booking = bookingRepository.findById(id);
        if(booking.isEmpty()) throw new RuntimeException("Бронь не найдена");
        return toDto(booking.get());
    }

    public BookingDto create(long id, BookingDto dto) {

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Optional<Room> roomOptional = roomRepository.findById(id);
        if(roomOptional.isEmpty()) throw new NotFoundRoomException();
        Room room = roomOptional.get();

        LocalDateTime start = dto.getStartDate();
        LocalDateTime end = dto.getEndDate();

        if(start == null || end == null || !start.isBefore(end)){
            throw new IncorrectDataException();
        }

        if (bookingRepository.findByRoomId(id).stream()
                .anyMatch(b -> start.isBefore(b.getEndDate()) && end.isAfter(b.getStartDate()))) {
            throw new RuntimeException("Даты уже заняты");
        }

        long hours = ChronoUnit.HOURS.between(start, end);
        BigDecimal totalPrice = room.getPrice().multiply(BigDecimal.valueOf(hours));
        if (hours <= 0) throw new LittleTimeException();

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setUser(user);
        booking.setStartDate(start);
        booking.setEndDate(end);
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.PENDING);

        bookingRepository.save(booking);
        return toDto(booking);
    }

    public List<BookingDto> getMyBookings(){
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return bookingRepository.findByUserId(user.getId()).stream().map(this::toDto).toList();
    }

    public void cancelBooking(long id){
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Optional<Booking> bookingOpt = bookingRepository.findById(id);

        if(bookingOpt.isEmpty()) throw new NotFoundBookingException();

        Booking booking = bookingOpt.get();

        if(booking.getUser().getId() != user.getId()) throw new RuntimeException("Только автор может отменить бронь");

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    public void deleteById(Long id) {
        bookingRepository.deleteById(id);
    }

    private BookingDto toDto(Booking booking) {
        BookingDto dto = new BookingDto();
        dto.setId(booking.getId());
        dto.setRoomId(booking.getRoom().getId());
        dto.setStartDate(booking.getStartDate());
        dto.setEndDate(booking.getEndDate());
        dto.setTotalPrice(booking.getTotalPrice());
        dto.setStatus(booking.getStatus());
        return dto;
    }
}
