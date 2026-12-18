package fr.coda.traineau;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class TraineauxTest {
    @Test
    void regleR1_horodatagesValidesEtInvalides() {
        // Valides (dont décalage +05:45 et Z)
        assertInstanceOf(Result.Ok.class, Traineau.parserLigne(2, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;1"));
        assertInstanceOf(Result.Ok.class, Traineau.parserLigne(2, "2026-12-24T20:00:00+05:45;SLD-0001-A;Katmandou;1"));

        // Invalides : date impossible, heure 24+, sans décalage, sans secondes
        assertErreur(Erreur.HORODATAGE, "2026-02-29T12:00:00Z;SLD-0001-A;Paris;1");
        assertErreur(Erreur.HORODATAGE, "2026-12-24T24:00:00Z;SLD-0001-A;Paris;1");
        assertErreur(Erreur.HORODATAGE, "2026-12-24T20:00:00;SLD-0001-A;Paris;1");
        assertErreur(Erreur.HORODATAGE, "2026-12-24T20:00Z;SLD-0001-A;Paris;1");
    }

    private static void assertErreur(Erreur attendue, String ligne) {
        var res = Traineau.parserLigne(2, ligne);
        var err = assertInstanceOf(Result.Err.class, res);
        assertEquals(attendue, ((Modeles.ErreurLigne) err.erreur()).raison());
    }

    @Test
    void regleR2_codesValidesEtInvalides() {
        assertInstanceOf(Result.Ok.class, Traineau.parserLigne(2, "2026-12-24T20:00:00Z;SLD-0000-Z;Paris;1"));

        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;sld-0042-a;Paris;1");
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;SLD-42-A;Paris;1");
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;SLD-0042-AB;Paris;1");
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;ABC-0042-A;Paris;1");
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;;Paris;1");
    }

    @Test
    void regleR3_cadeauxValidesEtInvalides() {
        assertInstanceOf(Result.Ok.class, Traineau.parserLigne(2, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;1"));

        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;0");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;-2");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;3.5");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;1e2");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;douze");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;99999999999999");
    }
}
