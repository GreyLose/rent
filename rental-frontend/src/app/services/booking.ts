import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Booking } from '../components/dto/booking-dto';

@Injectable({ providedIn: 'root' })
export class BookingService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080';

  createBooking(roomId: number, startDate: string, endDate: string): Observable<Booking> {
    return this.http.post<Booking>(
      `${this.baseUrl}/bookings/rooms/${roomId}`, 
      { startDate, endDate }
    );
  }

  getMyBookings(): Observable<Booking[]> {
    return this.http.get<Booking[]>(`${this.baseUrl}/bookings/my`);
  }

  cancelBooking(id: number): Observable<Booking> {
    return this.http.patch<Booking>(
      `${this.baseUrl}/bookings/${id}/cancel`, 
      {} // пустой body для PATCH
    );
  }

  deleteBooking(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/bookings/${id}`);
  }
}