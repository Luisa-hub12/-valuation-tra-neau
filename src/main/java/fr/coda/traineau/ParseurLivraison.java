package fr.coda.traineau;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.regex.Pattern;

import static fr.coda.traineau.Modeles.*;

public class ParseurLivraison {

    private static final Pattern REGEX_HORODATAGE =
            Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(Z|[+-]\\d{2}:\\d{2})$");
    private static final Pattern REGEX_CODE = Pattern.compile("^SLD-\\d{4}-[A-Z]$");
    private static final Pattern REGEX_CADEAUX = Pattern.compile("^\\d+$");

    public static Result<Livraison, ErreurLigne> parserLigne(int numeroLigne, String ligne) {
        String[] champs = ligne.split(";", -1);
        if (champs.length != 4) {
            return erreur(numeroLigne, Erreur.FORMAT);
        }

        Optional<Instant> instant = parserHorodatage(champs[0]);
        if (instant.isEmpty()) {
            return erreur(numeroLigne, Erreur.HORODATAGE);
        }

        if (!REGEX_CODE.matcher(champs[1]).matches()) {
            return erreur(numeroLigne, Erreur.CODE);
        }

        Optional<Integer> cadeaux = parserCadeaux(champs[3]);
        if (cadeaux.isEmpty()) {
            return erreur(numeroLigne, Erreur.CADEAUX);
        }

        return new Result.Ok<>(new Livraison(numeroLigne, instant.get(), champs[1], champs[2], cadeaux.get()));
    }

    private static Result<Livraison, ErreurLigne> erreur(int numeroLigne, Erreur raison) {
        return new Result.Err<>(new ErreurLigne(numeroLigne, raison));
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
            if (valeur <= 0) {
                return Optional.empty();
            }
            return Optional.of(valeur);
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
