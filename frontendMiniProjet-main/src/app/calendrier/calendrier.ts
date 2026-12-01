import {
  AfterViewInit,
  ChangeDetectorRef,
  Component,
  ElementRef,
  OnDestroy,
  OnInit,
  ViewChild,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Calendar as FullCalendar, EventInput } from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import timeGridPlugin from '@fullcalendar/timegrid';
import interactionPlugin from '@fullcalendar/interaction';
import frLocale from '@fullcalendar/core/locales/fr';
import * as bootstrap from 'bootstrap';
import { Reservation } from '../model/reservation';
import { Salle } from '../model/salle';
import { ReservationService } from '../service/reservation-service';
import { SalleService } from '../service/salle-service';
import { AuthService } from '../service/auth-service';
import { ToastService } from '../service/toast-service';

@Component({
  selector: 'app-calendrier',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './calendrier.html',
  styleUrl: './calendrier.css',
})
export class Calendrier implements OnInit, AfterViewInit, OnDestroy {
  @ViewChild('calendarEl') calendarEl!: ElementRef<HTMLDivElement>;

  private calendar: FullCalendar | null = null;
  private modalInstance: any;

  reservations: Reservation[] = [];
  salles: Salle[] = [];
  selectedSalleId: number | 'ALL' = 'ALL';
  selectedReservation?: Reservation;
  errorMessage = '';

  constructor(
    private reservationService: ReservationService,
    private salleService: SalleService,
    public auth: AuthService,
    private toastService: ToastService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadSalles();
    this.loadReservations();
  }

  ngAfterViewInit(): void {
    this.initCalendar();
  }

  ngOnDestroy(): void {
    this.calendar?.destroy();
    this.calendar = null;
  }

  private initCalendar(): void {
    if (!this.calendarEl?.nativeElement) return;

    this.calendar = new FullCalendar(this.calendarEl.nativeElement, {
      plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
      locale: frLocale,
      initialView: 'dayGridMonth',
      height: 'auto',
      firstDay: 1,
      editable: false,
      headerToolbar: {
        left: 'prev,next today',
        center: 'title',
        right: 'dayGridMonth,timeGridWeek,timeGridDay',
      },
      buttonText: {
        today: "Aujourd'hui",
        month: 'Mois',
        week: 'Semaine',
        day: 'Jour',
      },
      events: this.buildEvents(),
      eventClick: (info) => {
        const res = info.event.extendedProps['reservation'] as Reservation | undefined;
        if (res) {
          this.openEventModal(res);
        }
      },
      dateClick: (info) => {
        const dateStr = info.dateStr.slice(0, 10);
        const queryParams: any = {
          start: `${dateStr}T09:00`,
          end: `${dateStr}T11:00`,
          new: '1',
        };
        if (this.selectedSalleId !== 'ALL') {
          queryParams.salleId = this.selectedSalleId;
        }
        this.router.navigate(['/reservations'], { queryParams });
      },
    });

    this.calendar.render();
  }

  loadSalles(): void {
    this.salleService.getSalles().subscribe({
      next: (data) => {
        this.salles = data;
        this.cdr.detectChanges();
      },
      error: () => {},
    });
  }

  loadReservations(): void {
    this.errorMessage = '';
    // Appelle /reservations/calendrier : complet pour ADMIN, anonymisé pour USER
    this.reservationService.getCalendrier().subscribe({
      next: (data) => {
        this.reservations = data;
        this.refreshCalendar();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage =
          typeof err.error === 'string' ? err.error : 'Erreur lors du chargement du calendrier';
        this.cdr.detectChanges();
      },
    });
  }

  refreshCalendar(): void {
    if (!this.calendar) return;
    this.calendar.removeAllEvents();
    this.calendar.addEventSource(this.buildEvents());
  }

  private buildEvents(): EventInput[] {
    return this.reservations
      .filter((r) => this.selectedSalleId === 'ALL' || Number(r.salle?.id) === Number(this.selectedSalleId))
      .map((r) => {
        const color = this.getStatusColor(r.statut);
        return {
          id: String(r.id),
          title: `${r.salle?.nom || 'Salle'} - ${r.titreEvenement}`,
          start: r.dateDebut,
          end: r.dateFin,
          backgroundColor: color,
          borderColor: color,
          textColor: '#ffffff',
          extendedProps: { reservation: r },
        };
      });
  }

  private getStatusColor(statut: string): string {
    switch (statut) {
      case 'CONFIRMEE':
        return '#198754';
      case 'EN_ATTENTE':
        return '#fd7e14';
      case 'REFUSEE':
        return '#dc3545';
      default:
        return '#6c757d';
    }
  }

  openEventModal(res: Reservation): void {
    this.selectedReservation = res;
    this.cdr.detectChanges();
    const modalEl = document.getElementById('calendarReservationModal');
    if (modalEl) {
      this.modalInstance = bootstrap.Modal.getOrCreateInstance(modalEl, {
        backdrop: 'static',
        keyboard: false,
      });
      this.modalInstance.show();
    }
  }

  changerStatut(id: number, statut: string): void {
    if (!this.auth.isAdmin()) return;
    this.reservationService.changerStatut(id, statut).subscribe({
      next: () => {
        this.modalInstance?.hide();
        this.loadReservations();
        this.toastService.show('Statut mis à jour avec succès', 'success');
      },
      error: (err) => {
        this.toastService.show(
          typeof err.error === 'string' ? err.error : 'Erreur lors de la mise à jour',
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
}
