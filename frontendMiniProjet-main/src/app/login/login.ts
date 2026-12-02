import { Component } from '@angular/core';
import { AuthService } from '../service/auth-service';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  credentials = { email: '', motDePasse: '' };
  error = '';
  isConnected = false;

  constructor(private auth: AuthService, private router: Router) {}

  onSubmit() {
    this.error = '';
    this.auth.login(this.credentials).subscribe({
      next: (response) => {
        if (response?.token) {
          localStorage.setItem('token', response.token);
          this.auth.saveToken(response.token);
        }
        this.router.navigate(['/home']);
      },
      error: () => {
        this.error = 'Identifiants incorrects';
      },
    });
  }
}
