import { Salle } from './salle';
import { Utilisateur } from './utilisateur';

export interface Reservation {
  id: number;
  dateDebut: string;
  dateFin: string;
  titreEvenement: string;
  description: string;
  statut: string;
  utilisateur?: Utilisateur;
  salle?: Salle;
}
