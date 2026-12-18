package fr.coda.traineau;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static fr.coda.traineau.Modeles.*;

public class Main {

    public static void main(String[] args) {
        String fichier = args.length > 0 ? args[0] : "livraisons.csv";
        try {
            var lignes = Files.readAllLines(Path.of(fichier), StandardCharsets.UTF_8);
            Rapport r = Traineau.genererRapport(lignes);

            System.out.println("=== RAPPORT (" + fichier + ") ===");
            System.out.println("1. Livraisons : " + r.nbLivraisons());
            System.out.println("  5 premières : " + r.cinqPremieresLivraisons());
            System.out.println("  5 dernières : " + r.cinqDernieresLivraisons());
            System.out.println("2. Top 10 villes : " + r.top10Villes());
            System.out.println("3. Total cadeaux : " + r.totalCadeaux());
            System.out.println("4. Hors fenêtre : " + r.nbAvance()
                    + " avance, "
                    + r.nbRetard()
                    + " retard -> "
                    + r.cinqPremiersHorsFenetre());
            System.out.println("5. Erreurs (" + r.nbErreurs()
                    + ") : "
                    + r.erreursParRaison()
                    + " -> "
                    + r.cinqPremieresErreurs());
        } catch (IOException e) {
            System.err.println("Erreur lecture " + fichier + " : " + e.getMessage());
        }
    }
}