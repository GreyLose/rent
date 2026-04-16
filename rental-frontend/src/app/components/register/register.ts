import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styles: [`
    form { max-width: 300px; margin: 40px auto; display: flex; flex-direction: column; gap: 10px; }
    input { padding: 8px; }
    button { padding: 10px; background: #28a745; color: #fff; border: none; cursor: pointer; }
    .msg { text-align: center; font-weight: bold; }
    .link { text-align: center; margin-top: 10px; }
  `]
})
export class Register {
  private auth = inject(AuthService);
  private router = inject(Router);
  username = '';
  password = '';
  email = '';
  message = '';

  onSubmit() {
    this.message = '';
    this.auth.register(this.username, this.password, this.email).subscribe({
      next: () => {
        this.message = '✅ Регистрация успешна! Перенаправляем...';
        setTimeout(() => this.router.navigate(['/login']), 1500);
      },
      error: (err) => this.message = `❌ ${err.error?.error || 'Ошибка регистрации'}`
    });
  }
}