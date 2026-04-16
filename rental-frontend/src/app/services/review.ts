import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Review } from '../components/dto/review-dto'

@Injectable({ providedIn: 'root' })
export class ReviewService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080';

  getRoomReviews(roomId: number): Observable<Review[]> {
    return this.http.get<Review[]>(`${this.baseUrl}/reviews/rooms/${roomId}`);
  }

  addReview(review: Review, roomId: number): Observable<Review> {
    return this.http.post<Review>(`${this.baseUrl}/reviews/rooms/${roomId}`, review);
  }
}