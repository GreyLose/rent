import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Room } from '../components/dto/room-dto';
import { Review } from '../components/dto/review-dto'
 
@Injectable({ providedIn: 'root' })
export class RoomService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080';

  getRooms(): Observable<Room[]> {
    return this.http.get<Room[]>(`${this.baseUrl}/rooms`);
  }

  searchRooms(city?: string, minPrice?: number, maxPrice?: number): Observable<Room[]> {
    let params: any = {};
    if (city) params.city = city;
    if (minPrice) params.minPrice = minPrice;
    if (maxPrice) params.maxPrice = maxPrice;
    
    return this.http.get<Room[]>(`${this.baseUrl}/rooms/search`, { params });
  }

  getRoom(id: number): Observable<Room> {
    return this.http.get<Room>(`${this.baseUrl}/rooms/${id}`);
  }

  getMyRooms(): Observable<Room[]> {
    return this.http.get<Room[]>(`${this.baseUrl}/rooms/mine`);
  }

  getRoomReviews(roomId: number): Observable<Review[]> {
    return this.http.get<Review[]>(`${this.baseUrl}/reviews/rooms/${roomId}`);
  }

  createRoom(roomData: any): Observable<Room> {
    return this.http.post<Room>(`${this.baseUrl}/rooms`, roomData);
  }
}

