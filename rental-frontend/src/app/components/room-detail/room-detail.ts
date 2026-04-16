import { Component, OnInit, inject, ChangeDetectorRef, ElementRef, ViewChild} from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { RoomService } from '../../services/room';
import { ReviewService } from '../../services/review';
import { BookingService } from '../../services/booking';
import { AuthService } from '../../services/auth';
import { FormsModule } from '@angular/forms';
import { Room } from '../dto/room-dto';
import { Review } from '../dto/review-dto';

@Component({
  selector: 'app-room-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './room-detail.html',
  styleUrls: ['./room-detail.css']
})
export class RoomDetail implements OnInit {
  roomService = inject(RoomService);
  bookingService = inject(BookingService);
  reviewService = inject(ReviewService);
  auth = inject(AuthService);
  route = inject(ActivatedRoute);
  private cdr = inject(ChangeDetectorRef);
  @ViewChild('sliderTrack') sliderTrack!: ElementRef;

  currentIndex = 0;
  room: Room | null = null;
  reviews: Review[] = [];
  startDate = '';
  endDate = '';
  message = '';
  error = '';
  isLoading = true;
  newReviewRating: number = 0;
  newReviewComment: string = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loadRoomAndReviews(id);
  }

  nextSlide(): void {
    if (!this.room?.photos) return;
    this.currentIndex++;
    if (this.currentIndex >= this.room.photos.length) {
      this.currentIndex = 0;
    }
    this.scrollToSlide();
  }

  prevSlide(): void {
    if (!this.room?.photos) return;
    this.currentIndex--;
    if (this.currentIndex < 0) {
      this.currentIndex = this.room.photos.length - 1;
    }
    this.scrollToSlide();
  }

  private scrollToSlide(): void {
    if (!this.sliderTrack) return;
    const containerWidth = this.sliderTrack.nativeElement.clientWidth;
    this.sliderTrack.nativeElement.scrollTo({
      left: this.currentIndex * containerWidth,
      behavior: 'smooth'
    });
  }

  loadRoomAndReviews(id: number): void {
    this.roomService.getRoom(id).subscribe({
      next: (roomData) => {
        this.room = roomData;
        
        if (roomData.photos && roomData.photos.length > 0) {
          this.isLoading = false;
          this.cdr.detectChanges();
        } else {
          this.isLoading = false;
          this.cdr.detectChanges();
        }
        
        this.loadReviews(id);
      },
      error: (err) => {
        console.error('Ошибка загрузки комнаты:', err);
        this.error = 'Не удалось загрузить комнату';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadReviews(roomId: number): void {
    this.reviewService.getRoomReviews(roomId).subscribe({
      next: (reviewsData) => {
        this.reviews = reviewsData;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Ошибка загрузки отзывов:', err);
        this.reviews = [];
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  bookRoom(): void {
    if (!this.room || !this.startDate || !this.endDate) {
      this.error = 'Заполните все поля';
      return;
    }

    this.bookingService.createBooking(this.room.id, this.startDate, this.endDate)
      .subscribe({
        next: () => {
          this.message = 'Бронь успешно создана!';
          this.error = '';
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Ошибка бронирования:', err);
          this.error = err.error?.error || 'Ошибка при бронировании';
          this.message = '';
          this.cdr.detectChanges();
        }
      });
  }

  submitReview(): void {
    if (!this.room || this.newReviewRating === 0 || !this.newReviewComment.trim()) {
      alert('Заполните все поля и поставьте оценку');
      return;
    }

    const reviewData: Review = {
      id: 0,
      roomId: this.room.id,
      userId: Number(sessionStorage.getItem('userId')),
      userName: 'Пользователь',
      rating: this.newReviewRating,
      comment: this.newReviewComment,
      date: new Date().toISOString()
    };

    this.reviewService.addReview(reviewData, this.room.id).subscribe({
      next: (newReview) => {
        this.reviews = [newReview, ...this.reviews];
        
        this.newReviewComment = '';
        this.newReviewRating = 0;
        
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Ошибка отправки отзыва:', err);
        alert('Не удалось отправить отзыв');
      }
    });
  }
}