package ru.ssau.todo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.ssau.todo.entity.Room;
import ru.ssau.todo.entity.RoomStatus;

import java.math.BigDecimal;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByCity(String city);

    List<Room> findByOwnerId(Long ownerId);

    List<Room> findByStatus(RoomStatus status);

    @Query(value = "SELECT r FROM Room r WHERE r.status = 'ACTIVE'" +
            "AND (:city IS NULL OR LOWER(r.city) = LOWER(:city)) " +
            "AND (:minPrice IS NULL OR r.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR r.price <= :maxPrice)")
    List<Room> findActiveByFilters(@Param("city") String city,@Param("minPrice") BigDecimal minPrice,@Param("maxPrice") BigDecimal maxPrice);

    List<Room> findByOwnerIdAndStatus(long id, RoomStatus status);

}
