package fr.coda.traineau;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import static fr.coda.traineau.Modeles.*;

public class Traineau {

    private static final Instant DEBUT_FENETRE = Instant.parse("2026-12-24T18:00:00Z");
    private static final Instant FIN_FENETRE = Instant.parse("2026-12-25T06:00:00Z");

    private static final Pattern REGEX_HORODATAGE =
            Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(Z|[+-]\\d{2}:\\d{2})$");
    private static final Pattern REGEX_CODE = Pattern.compile("^SLD-\\d{4}-[A-Z]$");
    private static final Pattern REGEX_CADEAUX = Pattern.compile("^\\d+$");

    public static Rapport genererRapport(List<String> lignes) {
        List<Livraison> dansFenetre = new ArrayList<>();
        List<HorsFenetre> horsFenetre = new ArrayList<>();
        List<ErreurLigne> erreurs = new ArrayList<>();

        for (int i = 0; i < lignes.size(); i++) {
            int numeroLigne = i + 1;
            String ligne = lignes.get(i);
            if (numeroLigne == 1 || ligne.isBlank()) {
                continue;
            }

            switch (parserLigne(numeroLigne, ligne)) {
                case Result.Err<Livraison, ErreurLigne>(var err) -> erreurs.add(err);
                case Result.Ok<Livraison, ErreurLigne>(var liv) ->
                        classerLivraison(liv, dansFenetre, horsFenetre);
            }
        }

        List<Livraison> triees = trierParUtc(dansFenetre);
        int nbAvance = compterStatut(horsFenetre, StatusHorsFenetre.AVANCE);
        int nbRetard = compterStatut(horsFenetre, StatusHorsFenetre.RETARD);

        return new Rapport(
                dansFenetre.size(),
                premiers(triees, 5),
                derniers(triees, 5),
                calculerTop10Villes(dansFenetre),
                sommeCadeaux(dansFenetre),
                nbAvance,
                nbRetard,
                premiers(horsFenetre, 5),
                erreurs.size(),
                compterErreurs(erreurs),
                premiers(erreurs, 5)
        );
    }

    private static void classerLivraison(
            Livraison liv, List<Livraison> dansFenetre, List<HorsFenetre> horsFenetre) {
        if (liv.instantUtc().isBefore(DEBUT_FENETRE)) {
            horsFenetre.add(new HorsFenetre(liv.numeroLigne(), liv.ville(), StatusHorsFenetre.AVANCE));
        } else if (!liv.instantUtc().isBefore(FIN_FENETRE)) {
            horsFenetre.add(new HorsFenetre(liv.numeroLigne(), liv.ville(), StatusHorsFenetre.RETARD));
        } else {
            dansFenetre.add(liv);
        }
    }

    private static List<Livraison> trierParUtc(List<Livraison> livraisons) {
        List<Livraison> copie = new ArrayList<>(livraisons);
        copie.sort(Comparator.comparing(Livraison::instantUtc)
                .thenComparingInt(Livraison::numeroLigne));
        return List.copyOf(copie);
    }

    private static List<VilleTotal> calculerTop10Villes(List<Livraison> livraisons) {
        Map<String, Integer> parVille = new HashMap<>();
        for (Livraison liv : livraisons) {
            parVille.put(liv.ville(), parVille.getOrDefault(liv.ville(), 0) + liv.cadeaux());
        }

        List<VilleTotal> villes = new ArrayList<>();
        for (var entry : parVille.entrySet()) {
            villes.add(new VilleTotal(entry.getKey(), entry.getValue()));
        }
        villes.sort(Comparator.comparingInt(VilleTotal::totalCadeaux).reversed()
                .thenComparing(VilleTotal::ville));
        return premiers(villes, 10);
    }

    private static int sommeCadeaux(List<Livraison> livraisons) {
        int total = 0;
        for (Livraison liv : livraisons) {
            total += liv.cadeaux();
        }
        return total;
    }

    private static int compterStatut(List<HorsFenetre> liste, StatusHorsFenetre statut) {
        int total = 0;
        for (HorsFenetre h : liste) {
            if (h.statut() == statut) {
                total++;
            }
        }
        return total;
    }

    private static Map<Erreur, Long> compterErreurs(List<ErreurLigne> erreurs) {
        Map<Erreur, Long> compteur = new EnumMap<>(Erreur.class);
        for (Erreur e : Erreur.values()) {
            compteur.put(e, 0L);
        }
        for (ErreurLigne err : erreurs) {
            compteur.put(err.raison(), compteur.get(err.raison()) + 1);
        }
        return Map.copyOf(compteur);
    }

    private static <T> List<T> premiers(List<T> liste, int max) {
        return List.copyOf(liste.subList(0, Math.min(max, liste.size())));
    }

    private static <T> List<T> derniers(List<T> liste, int max) {
        int debut = Math.max(0, liste.size() - max);
        return List.copyOf(liste.subList(debut, liste.size()));
    }

    public static Result<Livraison, ErreurLigne> parserLigne(int numeroLigne, String ligne) {
        String[] champs = ligne.split(";", -1);
        if (champs.length != 4) {
            return new Result.Err<>(new ErreurLigne(numeroLigne, Erreur.FORMAT));
        }

        Optional<Instant> instant = parserHorodatage(champs[0]);
        if (instant.isEmpty()) {
            return new Result.Err<>(new ErreurLigne(numeroLigne, Erreur.HORODATAGE));
        }

        if (!REGEX_CODE.matcher(champs[1]).matches()) {
            return new Result.Err<>(new ErreurLigne(numeroLigne, Erreur.CODE));
        }

        Optional<Integer> cadeaux = parserCadeaux(champs[3]);
        if (cadeaux.isEmpty()) {
            return new Result.Err<>(new ErreurLigne(numeroLigne, Erreur.CADEAUX));
        }

        return new Result.Ok<>(new Livraison(numeroLigne, instant.get(), champs[1], champs[2], cadeaux.get()));
    }

    static Optional<Instant> parserHorodatage(String texte) {
        if (!REGEX_HORODATAGE.matcher(texte).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(OffsetDateTime.parse(texte).toInstant());
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    static Optional<Integer> parserCadeaux(String texte) {
        if (!REGEX_CADEAUX.matcher(texte).matches()) {
            return Optional.empty();
        }
        try {
            int valeur = Integer.parseInt(texte);
            return valeur > 0 ? Optional.of(valeur) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}