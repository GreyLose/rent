import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styles: [`
    form { max-width: 300px; margin: 40px auto; display: flex; flex-direction: column; gap: 10px; }
    input { padding: 8px; }
    button { padding: 10px; background: #007bff; color: #fff; border: none; cursor: pointer; }
    .error { color: red; text-align: center; }
    .link { text-align: center; margin-top: 10px; }
  `]
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);
  username = '';
  password = '';
  error = '';

  onSubmit() {
    this.error = '';
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigate(['/rooms']),
      error: () => this.error = 'Неверный логин или пароль'
    });
  }
}