import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Reservation } from '../model/reservation';

@Injectable({
  providedIn: 'root',
})
export class ReservationService {
  private apiUrl = 'http://localhost:8080/reservations';

  constructor(private http: HttpClient) {}

  /* 0 : Liste réservations (ADMIN : toutes, USER : ses réservations) */
  getReservations(): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(this.apiUrl);
  }

  /* 0b : Calendrier global de toutes les salles (anonymisé pour USER) */
  getCalendrier(): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.apiUrl}/calendrier`);
  }

  /* 1 : CREATION RESERVATION */
  createReservation(reservation: any): Observable<Reservation> {
    return this.http.post<Reservation>(this.apiUrl, reservation);
  }

  /* 2 : RECHERCHE RESERVATION PAR ID */
  getReservationById(id: number): Observable<Reservation> {
    return this.http.get<Reservation>(`${this.apiUrl}/${id}`);
  }

  /* 3 : SUPPRESSION RESERVATION (ADMIN uniquement) */
  deleteReservation(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`, { responseType: 'text' });
  }

  /* 4 : MISE A JOUR RESERVATION (ADMIN uniquement) */
  updateReservation(id: number, reservation: any): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.apiUrl}/${id}`, reservation);
  }

  /* 5 : RECHERCHE PAR MOT CLE */
  searchReservations(keyword: string): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.apiUrl}/search?keyword=${keyword}`);
  }

  /* 6 : CHANGER STATUT (ADMIN : CONFIRMEE / REFUSEE / ANNULEE) */
  changerStatut(id: number, statut: string): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.apiUrl}/${id}/statut?statut=${statut}`, {});
  }

  /* 7 : ANNULER RESERVATION (ADMIN ou USER propriétaire) */
  annulerReservation(id: number): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.apiUrl}/${id}/annuler`, {});
  }
}
