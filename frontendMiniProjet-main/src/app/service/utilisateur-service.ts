import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Utilisateur } from '../model/utilisateur';
import { Reservation } from '../model/reservation';

@Injectable({
  providedIn: 'root',
})
export class UtilisateurService {
  private apiUrl = 'http://localhost:8080/utilisateurs';

  constructor(private http: HttpClient) {}

  /* 0 : Liste utilisateurs */
  getUtilisateurs(): Observable<Utilisateur[]> {
    return this.http.get<Utilisateur[]>(this.apiUrl);
  }

  /* 1 : CREATION UTILISATEUR */
  createUtilisateur(utilisateur: Partial<Utilisateur>): Observable<Utilisateur> {
    return this.http.post<Utilisateur>(this.apiUrl, utilisateur);
  }

  /* 2 : RECHERCHE UTILISATEUR PAR ID */
  getUtilisateurById(id: number): Observable<Utilisateur> {
    return this.http.get<Utilisateur>(`${this.apiUrl}/${id}`);
  }

  /* 3 : SUPPRESSION UTILISATEUR */
  deleteUtilisateur(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`, { responseType: 'text' });
  }

  /* 4 : MISE A JOUR UTILISATEUR */
  updateUtilisateur(id: number, utilisateur: Partial<Utilisateur>): Observable<Utilisateur> {
    return this.http.put<Utilisateur>(`${this.apiUrl}/${id}`, utilisateur);
  }

  /* 5 : RECHERCHE PAR MOT CLE */
  searchUtilisateurs(keyword: string): Observable<Utilisateur[]> {
    return this.http.get<Utilisateur[]>(`${this.apiUrl}/search?keyword=${keyword}`);
  }

  /* 6 : LISTER RESERVATIONS D'UN UTILISATEUR */
  getReservationsByUtilisateur(utilisateurId: number): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.apiUrl}/${utilisateurId}/reservations`);
  }
}
