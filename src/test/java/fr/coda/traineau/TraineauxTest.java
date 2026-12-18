package fr.coda.traineau;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import java.util.List;

public class TraineauxTest {
    @Test
    void regleR1_horodatagesValidesEtInvalides() {
        // Valides (dont décalage +05:45 et Z)
        assertInstanceOf(Result.Ok.class, ParseurLivraison.parserLigne(2, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;1"));
        assertInstanceOf(Result.Ok.class, ParseurLivraison.parserLigne(2, "2026-12-24T20:00:00+05:45;SLD-0001-A;Katmandou;1"));

        // Invalides : date impossible, heure 24+, sans décalage, sans secondes
        assertErreur(Erreur.HORODATAGE, "2026-02-29T12:00:00Z;SLD-0001-A;Paris;1");
        assertErreur(Erreur.HORODATAGE, "2026-12-24T24:00:00Z;SLD-0001-A;Paris;1");
        assertErreur(Erreur.HORODATAGE, "2026-12-24T20:00:00;SLD-0001-A;Paris;1");
        assertErreur(Erreur.HORODATAGE, "2026-12-24T20:00Z;SLD-0001-A;Paris;1");
    }

    private static void assertErreur(Erreur attendue, String ligne) {
        var res = ParseurLivraison.parserLigne(2, ligne);
        var err = assertInstanceOf(Result.Err.class, res);
        assertEquals(attendue, ((Modeles.ErreurLigne) err.erreur()).raison());
    }

    @Test
    void regleR2_codesValidesEtInvalides() {
        assertInstanceOf(Result.Ok.class, ParseurLivraison.parserLigne(2, "2026-12-24T20:00:00Z;SLD-0000-Z;Paris;1"));

        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;sld-0042-a;Paris;1");
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;SLD-42-A;Paris;1");
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;SLD-0042-AB;Paris;1");
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;ABC-0042-A;Paris;1");
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;;Paris;1");
    }

    @Test
    void regleR3_cadeauxValidesEtInvalides() {
        assertInstanceOf(Result.Ok.class, ParseurLivraison.parserLigne(2, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;1"));

        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;0");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;-2");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;3.5");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;1e2");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;douze");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;");
        assertErreur(Erreur.CADEAUX, "2026-12-24T20:00:00Z;SLD-0001-A;Paris;99999999999999");
    }

    @Test
    void regleR4_bornesFenetreUtc() {
        var rapport = Traineau.genererRapport(List.of(
                "horodatage;code;ville;cadeaux",
                "2026-12-24T17:59:59Z;SLD-0001-A;Avance;1",
                "2026-12-24T18:00:00Z;SLD-0001-A;DebutInclus;2",
                "2026-12-25T00:00:00+06:00;SLD-0001-A;DebutViaFuseau;3",
                "2026-12-25T05:59:59Z;SLD-0001-A;FinIncluse;4",
                "2026-12-25T06:00:00Z;SLD-0001-A;FinExclue;5"
        ));

        assertEquals(3, rapport.nbLivraisons());
        assertEquals(9, rapport.totalCadeaux());
        assertEquals(1, rapport.nbAvance());
        assertEquals(1, rapport.nbRetard());
    }

    @Test
    void regleR5_prioriteErreursEtNumeroLigne() {
        assertErreur(Erreur.FORMAT, "trop;peu;champs");
        assertErreur(Erreur.FORMAT, "a;b;c;d;e");

        // Plusieurs erreurs sur la même ligne
        assertErreur(Erreur.HORODATAGE, "invalide;mauvais_code;Paris;-5");
        // Horodatage OK, code faux et cadeaux faux
        assertErreur(Erreur.CODE, "2026-12-24T20:00:00Z;mauvais_code;Paris;-5");

        // Les lignes vides comptent dans les numéros de ligne
        var rapport = Traineau.genererRapport(List.of(
                "horodatage;code;ville;cadeaux",
                "",
                "ligne_invalide"
        ));
        assertEquals(1, rapport.nbErreurs());
        assertEquals(3, rapport.cinqPremieresErreurs().getFirst().numeroLigne());
    }

    @Test
    void should_be_ok_if_listeVideTop10EtEgaliteUtc() {
        var vide = Traineau.genererRapport(List.of());
        assertEquals(0, vide.nbLivraisons());
        assertEquals(0, vide.totalCadeaux());
        assertEquals(0, vide.nbErreurs());

        var rapport = Traineau.genererRapport(List.of(
                "horodatage;code;ville;cadeaux",
                "2026-12-24T20:00:00Z;SLD-0001-A;Ville01;11",
                "2026-12-24T21:00:00+01:00;SLD-0002-B;Ville02;10",
                "2026-12-24T20:00:00Z;SLD-0003-C;Ville03;9",
                "2026-12-24T20:00:00Z;SLD-0004-D;Ville04;8",
                "2026-12-24T20:00:00Z;SLD-0005-E;Ville05;7",
                "2026-12-24T20:00:00Z;SLD-0006-F;Ville06;6",
                "2026-12-24T20:00:00Z;SLD-0007-G;Ville07;5",
                "2026-12-24T20:00:00Z;SLD-0008-H;Ville08;4",
                "2026-12-24T20:00:00Z;SLD-0009-I;Ville09;3",
                "2026-12-24T20:00:00Z;SLD-0010-J;Ville10;2",
                "2026-12-24T20:00:00Z;SLD-0011-K;Ville11;1"
        ));

        assertEquals(10, rapport.top10Villes().size());
        assertEquals("Ville10", rapport.top10Villes().getLast().ville());
        // Toutes les lignes ont le même instant UTC (20:00Z) : l'ordre du fichier (lignes 2, 3, 4...) est conservé
        assertEquals(2, rapport.cinqPremieresLivraisons().get(0).numeroLigne());
        assertEquals(3, rapport.cinqPremieresLivraisons().get(1).numeroLigne());
    }
}
