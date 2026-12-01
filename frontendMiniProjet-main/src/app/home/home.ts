import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../service/auth-service';
import { SalleService } from '../service/salle-service';
import { ReservationService } from '../service/reservation-service';
import { UtilisateurService } from '../service/utilisateur-service';

@Component({
  selector: 'app-home',
  imports: [RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home implements OnInit {
  totalSalles = 0;
  sallesDisponibles = 0;
  totalReservations = 0;
  reservationsEnAttente = 0;
  reservationsAcceptees = 0;
  totalUtilisateurs = 0;

  constructor(
    public auth: AuthService,
    private salleService: SalleService,
    private reservationService: ReservationService,
    private utilisateurService: UtilisateurService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.salleService.getSalles().subscribe({
      next: (salles) => {
        this.totalSalles = salles.length;
        this.sallesDisponibles = salles.filter((s) => s.disponibilite).length;
        this.cdr.detectChanges();
      },
      error: () => {},
    });

    this.reservationService.getReservations().subscribe({
      next: (reservations) => {
        this.totalReservations = reservations.length;
        this.reservationsEnAttente = reservations.filter((r) => r.statut === 'EN_ATTENTE').length;
        this.reservationsAcceptees = reservations.filter((r) => r.statut === 'CONFIRMEE').length;
        this.cdr.detectChanges();
      },
      error: () => {},
    });

    if (this.auth.isAdmin()) {
      this.utilisateurService.getUtilisateurs().subscribe({
        next: (users) => {
          this.totalUtilisateurs = users.length;
          this.cdr.detectChanges();
        },
        error: () => {},
      });
    }
  }
}
