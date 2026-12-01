import { ChangeDetectorRef, Component } from '@angular/core';
import { SalleService } from '../service/salle-service';
import { Salle } from '../model/salle';
import { CommonModule } from '@angular/common';
import { NgxPaginationModule } from 'ngx-pagination';
import { Reservation } from '../model/reservation';
import * as bootstrap from 'bootstrap';
import { ToastService } from '../service/toast-service';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../service/auth-service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-salles',
  imports: [CommonModule, NgxPaginationModule, FormsModule],
  templateUrl: './salles.html',
  styleUrl: './salles.css',
})
export class Salles {
  salles: Salle[] = [];
  errorMessage = '';
  p: number = 1;
  selectedSalle: Salle | undefined;
  reservations: Reservation[] = [];

  nomSalle: string = '';
  capaciteSalle: number = 10;
  localisationSalle: string = '';
  descriptionSalle: string = '';
  disponibiliteSalle: boolean = true;

  errorMessageModal = '';
  selectedId: number | undefined;

  private modalInstance: any;
  private modalInstance2: any;
  private modalInstance3: any;
  private modalInstance4: any;

  editSalle?: Salle;
  keyword: string = '';

  constructor(
    private salleService: SalleService,
    private toastService: ToastService,
    public auth: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadSalles();
  }

  loadSalles(): void {
    this.errorMessage = '';
    this.salleService.getSalles().subscribe({
      next: (data) => {
        this.salles = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = typeof err.error === 'string' ? err.error : 'Erreur lors du chargement des salles';
        this.cdr.detectChanges();
      },
    });
  }

  onSubmit(form: any): void {
    if (!this.auth.isAdmin() || form.invalid) return;
    const newSalle = {
      nom: this.nomSalle,
      capacite: this.capaciteSalle,
      localisation: this.localisationSalle,
      description: this.descriptionSalle,
      disponibilite: this.disponibiliteSalle,
    };

    this.salleService.createSalle(newSalle).subscribe({
      next: () => {
        this.loadSalles();
        form.reset();
        this.modalInstance?.hide();
        this.toastService.show('Ajout effectué avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(typeof err.error === 'string' ? err.error : "Erreur lors de l'ajout", 'danger');
      },
    });
  }

  confirmDelete() {
    if (!this.auth.isAdmin() || !this.selectedId) return;

    this.salleService.deleteSalle(this.selectedId).subscribe({
      next: () => {
        this.loadSalles();
        this.modalInstance2?.hide();
        this.toastService.show('Suppression effectuée avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(typeof err.error === 'string' ? err.error : 'Erreur lors de la suppression', 'danger');
      },
    });
  }

  confirmEdit() {
    if (!this.auth.isAdmin() || !this.editSalle) return;

    this.salleService.updateSalle(this.editSalle.id, this.editSalle).subscribe({
      next: () => {
        this.loadSalles();
        this.modalInstance3?.hide();
        this.toastService.show('Mise à jour effectuée avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(typeof err.error === 'string' ? err.error : 'Erreur lors de la mise à jour', 'danger');
      },
    });
  }

  openAddModal() {
    if (!this.auth.isAdmin()) return;
    this.nomSalle = '';
    this.capaciteSalle = 10;
    this.localisationSalle = '';
    this.descriptionSalle = '';
    this.disponibiliteSalle = true;
    this.errorMessageModal = '';
    const modalElement = document.getElementById('addSalleModal');
    if (modalElement) {
      this.modalInstance = bootstrap.Modal.getOrCreateInstance(modalElement, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance.show();
    }
  }

  openDeleteModal(id: number) {
    if (!this.auth.isAdmin()) return;
    this.selectedId = id;
    this.errorMessageModal = '';
    this.cdr.detectChanges();
    const modalElement2 = document.getElementById('deleteSalleModal');
    if (modalElement2) {
      this.modalInstance2 = bootstrap.Modal.getOrCreateInstance(modalElement2, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance2.show();
    }
  }

  openEditModal(salle: Salle) {
    if (!this.auth.isAdmin()) return;
    this.editSalle = { ...salle };
    this.errorMessageModal = '';
    this.cdr.detectChanges();
    const modalElement3 = document.getElementById('editSalleModal');
    if (modalElement3) {
      this.modalInstance3 = bootstrap.Modal.getOrCreateInstance(modalElement3, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance3.show();
    }
  }

  openListingReservationsModal(salle: Salle) {
    this.selectedSalle = salle;
    this.errorMessageModal = '';
    this.reservations = [];
    this.salleService.getReservationsBySalle(salle.id).subscribe({
      next: (data) => {
        this.reservations = data;
        this.cdr.detectChanges();
        const modalElement4 = document.getElementById('listingReservationsBySalleModal');
        if (modalElement4) {
          this.modalInstance4 = bootstrap.Modal.getOrCreateInstance(modalElement4, {
            backdrop: 'static',
            keyboard: false,
          });
          this.modalInstance4.show();
        }
      },
      error: (err) => {
        this.toastService.show(typeof err.error === 'string' ? err.error : 'Erreur lors du chargement', 'danger');
      },
    });
  }

  reserverSalle(salle: Salle) {
    this.router.navigate(['/reservations'], { queryParams: { salleId: salle.id, new: '1' } });
  }

  reserverDepuisModal() {
    if (!this.selectedSalle) return;
    this.modalInstance4?.hide();
    this.reserverSalle(this.selectedSalle);
  }

  filterSalles() {
    this.salleService.searchSalles(this.keyword).subscribe({
      next: (data) => {
        this.salles = data;
        this.p = 1;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.toastService.show(typeof err.error === 'string' ? err.error : 'Erreur lors de la recherche', 'danger');
      },
    });
  }
}
