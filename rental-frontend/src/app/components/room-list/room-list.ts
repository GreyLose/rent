import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RoomService } from '../../services/room';
import { Room } from '../dto/room-dto';

@Component({
  selector: 'app-room-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './room-list.html',
  styleUrls: ['./room-list.css']
})
export class RoomList implements OnInit {
  roomService = inject(RoomService);
  private cdr = inject(ChangeDetectorRef);

  rooms: Room[] = [];
  isLoading = true;

  ngOnInit(): void {
  console.log(' isLoading:', this.isLoading); 
  this.loadRooms();
}

loadRooms(): void {
    this.roomService.getRooms().subscribe({
      next: (data) => {

        this.rooms = data;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Ошибка:', err);
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }
}
