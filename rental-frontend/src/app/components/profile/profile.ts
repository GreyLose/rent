import { Component, OnInit, inject, ChangeDetectorRef} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProfileService, UserProfile } from '../../services/profile';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.html',
  styleUrls: ['./profile.css']
})

export class ProfileComponent implements OnInit {
  private profileService = inject(ProfileService);
  private cdr = inject(ChangeDetectorRef);

  user: UserProfile | null = null;
  loading = true;
  saving = false;
  message = '';
  error = '';

  ngOnInit() {
    this.loadProfile();
  }

  loadProfile() {
    this.profileService.getProfile().subscribe({
      next: (data) => {
        this.user = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Ошибка загрузки профиля:', err);
        this.error = 'Не удалось загрузить профиль. Возможно, вы не авторизованы.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  save() {
    if (!this.user) return;

    this.saving = true;
    this.message = '';
    this.error = '';

    this.profileService.updateProfile(this.user).subscribe({
      next: (data) => {
        this.user = data;
        this.saving = false;
        this.message = 'Профиль успешно обновлен!';
        setTimeout(() => this.message = '', 3000);
      },
      error: (err) => {
        console.error('Ошибка сохранения:', err);
        this.saving = false;
        this.error = 'Не удалось сохранить изменения. Проверьте данные.';
      }
    });
  }
}