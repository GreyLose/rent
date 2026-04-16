import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { RoomService } from '../../services/room';

@Component({
  selector: 'app-create-room',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-room.html',
  styleUrls: ['./create-room.css']
})
export class CreateRoomComponent {
  roomService = inject(RoomService);
  router = inject(Router);

  form = {
    name: '', city: '', address: '',
    price: null as number | null,
    area: null as number | null,
    description: '',
    amenities: ''
  };

  error = '';
  saving = false;

  onSubmit() {
    if (!this.form.name || !this.form.price || !this.form.city) {
      this.error = 'Заполните обязательные поля';
      return;
    }

    this.saving = true;
    
    const payload = {
      name: this.form.name,
      city: this.form.city,
      address: this.form.address,
      price: this.form.price,
      area: this.form.area,
      description: this.form.description,
      amenities: this.form.amenities 
        ? this.form.amenities.split(',').map((a: string) => a.trim()).filter((a: string) => a)
        : []
    };

    this.roomService.createRoom(payload).subscribe({
      next: () => this.router.navigate(['/rooms']),
      error: () => {
        this.error = 'Не удалось создать комнату';
        this.saving = false;
      }
    });
  }
}