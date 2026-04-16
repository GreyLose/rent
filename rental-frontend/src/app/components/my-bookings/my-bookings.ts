import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BookingService } from '../../services/booking';
import { RoomService } from '../../services/room';
import { Booking } from '../dto/booking-dto';
import { Room } from '../dto/room-dto';

@Component({
  selector: 'app-my-bookings',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './my-bookings.html'
})
export class MyBookings implements OnInit {
  bookingService = inject(BookingService);
  roomService = inject(RoomService);
  private cdr = inject(ChangeDetectorRef);
  
  bookings: Booking[] = [];
  rooms: Map<number, Room> = new Map(); // Хранилище комнат
  loading = true;

  ngOnInit() {
    this.loadBookings();
  }

  loadBookings() {
    this.bookingService.getMyBookings().subscribe({
      next: (data) => {
        this.bookings = data;
        // Загружаем информацию о комнатах
        this.loadRoomsForBookings(data);
      },
      error: (err) => {
        console.error('Ошибка загрузки броней:', err);
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadRoomsForBookings(bookings: Booking[]) {
    const uniqueRoomIds = [...new Set(bookings.map(b => b.roomId))];
    
    // Загружаем все уникальные комнаты
    Promise.all(uniqueRoomIds.map(id => 
      this.roomService.getRoom(id).toPromise()
    )).then(rooms => {
      rooms.forEach(room => {
        if (room) this.rooms.set(room.id, room);
      });
      this.loading = false;
      this.cdr.detectChanges();
    });
  }

  cancelBookings(id: number) {
    if (!confirm('Удалить бронь? Это освободит время.')) return;
  
    this.bookingService.deleteBooking(id).subscribe({
      next: () => this.loadBookings(),
      error: (err) => console.error('Ошибка удаления:', err)
    });
  }

  get activeBookings(): Booking[] {
    return this.bookings.filter(b => b.status !== 'CANCELLED');
  }
}