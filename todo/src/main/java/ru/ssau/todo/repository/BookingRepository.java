package ru.ssau.todo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.ssau.todo.entity.Booking;
import ru.ssau.todo.entity.Room;
import ru.ssau.todo.entity.User;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(long id);

    List<Booking> findByRoomId(long id);


    @Query(value = "select count(b) > 0 FROM Booking b WHERE b.room.id = :roomId AND b.status <> 'CANCELLED' " +
            "AND b.startDate < :endDate AND b.endDate > :startDate")
    boolean isRoomBooked(long roomId, LocalDateTime endDate, LocalDateTime startDate);
}
