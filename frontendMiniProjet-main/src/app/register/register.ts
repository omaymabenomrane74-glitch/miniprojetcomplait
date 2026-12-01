import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../service/auth-service';
import { ToastService } from '../service/toast-service';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  user = { nom: '', prenom: '', email: '', motDePasse: '', role: 'USER' };
  error = '';

  constructor(
    private auth: AuthService,
    private router: Router,
    private toastService: ToastService
  ) {}

  onSubmit() {
    this.error = '';
    this.auth.register(this.user).subscribe({
      next: () => {
        this.toastService.show('Inscription effectuée avec succès', 'success');
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.error = typeof err.error === 'string' ? err.error : "Erreur lors de l'inscription";
      },
    });
  }
}
