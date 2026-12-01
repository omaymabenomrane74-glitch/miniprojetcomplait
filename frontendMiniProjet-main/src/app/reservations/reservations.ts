import { ChangeDetectorRef, Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { NgxPaginationModule } from 'ngx-pagination';
import * as bootstrap from 'bootstrap';
import { Reservation } from '../model/reservation';
import { Salle } from '../model/salle';
import { Utilisateur } from '../model/utilisateur';
import { ReservationService } from '../service/reservation-service';
import { SalleService } from '../service/salle-service';
import { UtilisateurService } from '../service/utilisateur-service';
import { ToastService } from '../service/toast-service';
import { AuthService } from '../service/auth-service';

@Component({
  selector: 'app-reservations',
  imports: [CommonModule, NgxPaginationModule, FormsModule],
  templateUrl: './reservations.html',
  styleUrl: './reservations.css',
})
export class Reservations {
  reservations: Reservation[] = [];
  salles: Salle[] = [];
  sallesDisponibles: Salle[] = [];
  utilisateurs: Utilisateur[] = [];

  errorMessage = '';
  p: number = 1;
  selectedReservation: Reservation | undefined;
  reservationToCancel: Reservation | undefined;

  // Champs formulaire ajout
  titreEvenement: string = '';
  descriptionRes: string = '';
  salleId: number | null = null;
  utilisateurId: number | null = null;
  dateDebut: string = '';
  dateFin: string = '';

  errorMessageModal = '';
  selectedId: number | undefined;

  private modalInstance: any;
  private modalInstance2: any;
  private modalInstance3: any;
  private modalInstance4: any;
  private modalInstance5: any;

  editRes?: Reservation;
  editSalleId: number | null = null;
  keyword: string = '';

  constructor(
    private reservationService: ReservationService,
    private salleService: SalleService,
    private utilisateurService: UtilisateurService,
    private toastService: ToastService,
    public auth: AuthService,
    private route: ActivatedRoute,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadReservations();
    this.loadSalles();
    if (this.auth.isAdmin()) {
      this.loadUtilisateurs();
    }

    const openNewFromRoute = this.route.snapshot.data['openNew'] === true;

    this.route.queryParams.subscribe((params) => {
      if (openNewFromRoute || params['new'] === '1' || params['start'] || params['salleId']) {
        setTimeout(() => {
          this.openAddModal();
          if (params['start']) this.dateDebut = params['start'];
          if (params['end']) this.dateFin = params['end'];
          if (params['salleId']) this.salleId = Number(params['salleId']);
          this.cdr.detectChanges();
        }, 200);
      }
    });
  }

  loadReservations(): void {
    this.errorMessage = '';
    this.reservationService.getReservations().subscribe({
      next: (data) => {
        this.reservations = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage =
          typeof err.error === 'string' ? err.error : 'Erreur lors du chargement des réservations';
        this.cdr.detectChanges();
      },
    });
  }

  loadSalles(): void {
    this.salleService.getSalles().subscribe({
      next: (data) => {
        this.salles = data;
        this.sallesDisponibles = data.filter((s) => s.disponibilite);
        if (!this.salleId && this.sallesDisponibles.length > 0) {
          this.salleId = this.sallesDisponibles[0].id;
        }
        this.cdr.detectChanges();
      },
      error: () => {},
    });
  }

  loadUtilisateurs(): void {
    this.utilisateurService.getUtilisateurs().subscribe({
      next: (data) => {
        this.utilisateurs = data;
        this.cdr.detectChanges();
      },
      error: () => {},
    });
  }

  onSubmit(form: any): void {
    if (form.invalid || !this.salleId) return;

    const payload: any = {
      titreEvenement: this.titreEvenement,
      description: this.descriptionRes,
      dateDebut: this.normalizeDateTime(this.dateDebut),
      dateFin: this.normalizeDateTime(this.dateFin),
      salle: { id: this.salleId },
    };

    // Seul ADMIN peut préciser un autre utilisateur ; pour USER le backend utilise le JWT
    if (this.auth.isAdmin() && this.utilisateurId) {
      payload.utilisateur = { id: this.utilisateurId };
    }

    this.reservationService.createReservation(payload).subscribe({
      next: () => {
        this.loadReservations();
        form.reset();
        this.modalInstance?.hide();
        this.toastService.show('Réservation créée avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(
          typeof err.error === 'string' ? err.error : "Erreur lors de l'ajout",
          'danger'
        );
      },
    });
  }

  confirmCancel() {
    if (!this.reservationToCancel) return;

    this.reservationService.annulerReservation(this.reservationToCancel.id).subscribe({
      next: () => {
        this.loadReservations();
        this.modalInstance5?.hide();
        this.toastService.show('Réservation annulée avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(
          typeof err.error === 'string' ? err.error : "Erreur lors de l'annulation",
          'danger'
        );
      },
    });
  }

  confirmDelete() {
    if (!this.auth.isAdmin() || !this.selectedId) return;

    this.reservationService.deleteReservation(this.selectedId).subscribe({
      next: () => {
        this.loadReservations();
        this.modalInstance2?.hide();
        this.toastService.show('Suppression effectuée avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(
          typeof err.error === 'string' ? err.error : 'Erreur lors de la suppression',
          'danger'
        );
      },
    });
  }

  confirmEdit() {
    if (!this.auth.isAdmin() || !this.editRes) return;

    const payload: any = {
      titreEvenement: this.editRes.titreEvenement,
      description: this.editRes.description,
      dateDebut: this.normalizeDateTime(this.editRes.dateDebut),
      dateFin: this.normalizeDateTime(this.editRes.dateFin),
      statut: this.editRes.statut,
      salle: this.editSalleId ? { id: this.editSalleId } : this.editRes.salle,
    };

    this.reservationService.updateReservation(this.editRes.id, payload).subscribe({
      next: () => {
        this.loadReservations();
        this.modalInstance3?.hide();
        this.toastService.show('Mise à jour effectuée avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(
          typeof err.error === 'string' ? err.error : 'Erreur lors de la mise à jour',
          'danger'
        );
      },
    });
  }

  changerStatut(id: number, statut: string) {
    if (!this.auth.isAdmin()) return;

    this.reservationService.changerStatut(id, statut).subscribe({
      next: () => {
        this.loadReservations();
        this.modalInstance4?.hide();
        const label = statut === 'CONFIRMEE' ? 'acceptée' : statut === 'REFUSEE' ? 'refusée' : 'mise à jour';
        this.toastService.show(`Réservation ${label} avec succès`, 'success');
      },
      error: (err) => {
        this.toastService.show(
          typeof err.error === 'string' ? err.error : 'Erreur lors de la mise à jour du statut',
          'danger'
        );
      },
    });
  }

  openAddModal() {
    this.titreEvenement = '';
    this.descriptionRes = '';
    this.salleId = this.sallesDisponibles.length > 0 ? this.sallesDisponibles[0].id : null;
    this.utilisateurId = null;
    this.dateDebut = '';
    this.dateFin = '';
    this.errorMessageModal = '';
    this.cdr.detectChanges();
    const modalElement = document.getElementById('addReservationModal');
    if (modalElement) {
      this.modalInstance = bootstrap.Modal.getOrCreateInstance(modalElement, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance.show();
    }
  }

  openCancelModal(res: Reservation) {
    this.reservationToCancel = res;
    this.cdr.detectChanges();
    const modalElement5 = document.getElementById('cancelReservationModal');
    if (modalElement5) {
      this.modalInstance5 = bootstrap.Modal.getOrCreateInstance(modalElement5, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance5.show();
    }
  }

  openDeleteModal(id: number) {
    if (!this.auth.isAdmin()) return;
    this.selectedId = id;
    this.errorMessageModal = '';
    this.cdr.detectChanges();
    const modalElement2 = document.getElementById('deleteReservationModal');
    if (modalElement2) {
      this.modalInstance2 = bootstrap.Modal.getOrCreateInstance(modalElement2, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance2.show();
    }
  }

  openEditModal(res: Reservation) {
    if (!this.auth.isAdmin()) return;
    this.editRes = {
      ...res,
      dateDebut: this.toInputDateTime(res.dateDebut),
      dateFin: this.toInputDateTime(res.dateFin),
    };
    this.editSalleId = res.salle ? res.salle.id : null;
    this.errorMessageModal = '';
    this.cdr.detectChanges();
    const modalElement3 = document.getElementById('editReservationModal');
    if (modalElement3) {
      this.modalInstance3 = bootstrap.Modal.getOrCreateInstance(modalElement3, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance3.show();
    }
  }

  openDetailModal(res: Reservation) {
    this.selectedReservation = res;
    this.cdr.detectChanges();
    const modalElement4 = document.getElementById('detailReservationModal');
    if (modalElement4) {
      this.modalInstance4 = bootstrap.Modal.getOrCreateInstance(modalElement4, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance4.show();
    }
  }

  filterReservations() {
    this.reservationService.searchReservations(this.keyword).subscribe({
      next: (data) => {
        this.reservations = data;
        this.p = 1;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.toastService.show(
          typeof err.error === 'string' ? err.error : 'Erreur lors de la recherche',
          'danger'
        );
      },
    });
  }

  getStatutLabel(statut: string): string {
    switch (statut) {
      case 'CONFIRMEE':
        return 'Acceptée';
      case 'EN_ATTENTE':
        return 'En attente';
      case 'REFUSEE':
        return 'Refusée';
      case 'ANNULEE':
        return 'Annulée';
      default:
        return statut;
    }
  }

  private normalizeDateTime(val: string): string {
    if (!val) return '';
    return val.length === 16 ? `${val}:00` : val;
  }

  private toInputDateTime(val: string): string {
    if (!val) return '';
    return val.slice(0, 16);
  }
}
