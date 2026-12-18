package fr.coda.traineau;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public interface Modeles {
    record Livraison(int numeroLigne, Instant instantUtc, String code, String ville, int cadeaux) {}

    record HorsFenetre(int numeroLigne, String ville, StatusHorsFenetre statut) {}

    record ErreurLigne(int numeroLigne, Erreur raison) {}

    record VilleTotal(String ville, int totalCadeaux) {}

    record Rapport(
            int nbLivraisons,
            List<Livraison> cinqPremieresLivraisons,
            List<Livraison> cinqDernieresLivraisons,
            List<VilleTotal> top10Villes,
            int totalCadeaux,
            int nbAvance,
            int nbRetard,
            List<HorsFenetre> cinqPremiersHorsFenetre,
            int nbErreurs,
            Map<Erreur, Long> erreursParRaison,
            List<ErreurLigne> cinqPremieresErreurs
    ) {}
}