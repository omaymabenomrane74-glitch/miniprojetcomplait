import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Salle } from '../model/salle';
import { Reservation } from '../model/reservation';

@Injectable({
  providedIn: 'root',
})
export class SalleService {
  private apiUrl = 'http://localhost:8080/salles';

  constructor(private http: HttpClient) {}

  /* 0 : Liste salles */
  getSalles(): Observable<Salle[]> {
    return this.http.get<Salle[]>(this.apiUrl);
  }

  /* 1 : CREATION SALLE */
  createSalle(salle: Partial<Salle>): Observable<Salle> {
    return this.http.post<Salle>(this.apiUrl, salle);
  }

  /* 2 : RECHERCHE SALLE PAR ID */
  getSalleById(id: number): Observable<Salle> {
    return this.http.get<Salle>(`${this.apiUrl}/${id}`);
  }

  /* 3 : SUPPRESSION SALLE */
  deleteSalle(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`, { responseType: 'text' });
  }

  /* 4 : MISE A JOUR SALLE */
  updateSalle(id: number, salle: Salle): Observable<Salle> {
    return this.http.put<Salle>(`${this.apiUrl}/${id}`, salle);
  }

  /* 5 : RECHERCHE PAR MOT CLE */
  searchSalles(keyword: string): Observable<Salle[]> {
    return this.http.get<Salle[]>(`${this.apiUrl}/search?keyword=${keyword}`);
  }

  /* 6 : LISTER RESERVATIONS D'UNE SALLE */
  getReservationsBySalle(salleId: number): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.apiUrl}/${salleId}/reservations`);
  }
}
