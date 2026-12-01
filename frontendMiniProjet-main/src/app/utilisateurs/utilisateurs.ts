import { ChangeDetectorRef, Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NgxPaginationModule } from 'ngx-pagination';
import * as bootstrap from 'bootstrap';
import { Utilisateur } from '../model/utilisateur';
import { Reservation } from '../model/reservation';
import { UtilisateurService } from '../service/utilisateur-service';
import { ToastService } from '../service/toast-service';

@Component({
  selector: 'app-utilisateurs',
  imports: [CommonModule, NgxPaginationModule, FormsModule],
  templateUrl: './utilisateurs.html',
  styleUrl: './utilisateurs.css',
})
export class Utilisateurs {
  utilisateurs: Utilisateur[] = [];
  errorMessage = '';
  p: number = 1;
  selectedUtilisateur: Utilisateur | undefined;
  reservations: Reservation[] = [];

  nomUser: string = '';
  prenomUser: string = '';
  emailUser: string = '';
  motDePasseUser: string = '';
  roleUser: string = 'USER';

  errorMessageModal = '';
  selectedId: number | undefined;

  private modalInstance: any;
  private modalInstance2: any;
  private modalInstance3: any;
  private modalInstance4: any;

  editUser?: Utilisateur;
  keyword: string = '';

  constructor(
    private utilisateurService: UtilisateurService,
    private toastService: ToastService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadUtilisateurs();
  }

  loadUtilisateurs(): void {
    this.errorMessage = '';
    this.utilisateurService.getUtilisateurs().subscribe({
      next: (data) => {
        this.utilisateurs = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = typeof err.error === 'string' ? err.error : 'Erreur lors du chargement des utilisateurs';
        this.cdr.detectChanges();
      },
    });
  }

  onSubmit(form: any): void {
    if (form.invalid) return;
    const newUser = {
      nom: this.nomUser,
      prenom: this.prenomUser,
      email: this.emailUser,
      motDePasse: this.motDePasseUser,
      role: this.roleUser,
    };

    this.utilisateurService.createUtilisateur(newUser).subscribe({
      next: () => {
        this.loadUtilisateurs();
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
    if (!this.selectedId) return;

    this.utilisateurService.deleteUtilisateur(this.selectedId).subscribe({
      next: () => {
        this.loadUtilisateurs();
        this.modalInstance2?.hide();
        this.toastService.show('Suppression effectuée avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(typeof err.error === 'string' ? err.error : 'Erreur lors de la suppression', 'danger');
      },
    });
  }

  confirmEdit() {
    if (!this.editUser) return;

    this.utilisateurService.updateUtilisateur(this.editUser.id, this.editUser).subscribe({
      next: () => {
        this.loadUtilisateurs();
        this.modalInstance3?.hide();
        this.toastService.show('Mise à jour effectuée avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(typeof err.error === 'string' ? err.error : 'Erreur lors de la mise à jour', 'danger');
      },
    });
  }

  openAddModal() {
    this.nomUser = '';
    this.prenomUser = '';
    this.emailUser = '';
    this.motDePasseUser = '';
    this.roleUser = 'USER';
    this.errorMessageModal = '';
    const modalElement = document.getElementById('addUtilisateurModal');
    if (modalElement) {
      this.modalInstance = bootstrap.Modal.getOrCreateInstance(modalElement, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance.show();
    }
  }

  openDeleteModal(id: number) {
    this.selectedId = id;
    this.errorMessageModal = '';
    this.cdr.detectChanges();
    const modalElement2 = document.getElementById('deleteUtilisateurModal');
    if (modalElement2) {
      this.modalInstance2 = bootstrap.Modal.getOrCreateInstance(modalElement2, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance2.show();
    }
  }

  openEditModal(user: Utilisateur) {
    this.editUser = { ...user, motDePasse: '' };
    this.errorMessageModal = '';
    this.cdr.detectChanges();
    const modalElement3 = document.getElementById('editUtilisateurModal');
    if (modalElement3) {
      this.modalInstance3 = bootstrap.Modal.getOrCreateInstance(modalElement3, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance3.show();
    }
  }

  openListingReservationsModal(user: Utilisateur) {
    this.selectedUtilisateur = user;
    this.errorMessageModal = '';
    this.reservations = [];
    this.utilisateurService.getReservationsByUtilisateur(user.id).subscribe({
      next: (data) => {
        this.reservations = data;
        this.cdr.detectChanges();
        const modalElement4 = document.getElementById('listingReservationsByUtilisateurModal');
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

  filterUtilisateurs() {
    this.utilisateurService.searchUtilisateurs(this.keyword).subscribe({
      next: (data) => {
        this.utilisateurs = data;
        this.p = 1;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.toastService.show(typeof err.error === 'string' ? err.error : 'Erreur lors de la recherche', 'danger');
      },
    });
  }
}
