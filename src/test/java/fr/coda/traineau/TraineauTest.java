package fr.coda.traineau;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TraineauTest {
    @Test
    void should_read_file_livraisonexemple_correctly() throws IOException {
        List<String> lines = Traineau.readFile(("livraison-exemple.csv"), StrandardCharsets.UTF_8);

        var rapport = Traineau.genererRapport(lines);

        // 7 livraisons, 74 cadeaux, 3 hors fenêtre, 5 erreurs
        assertEquals(7, rapport.nbLivraisons());
        assertEquals(74, rapport.totalCadeaux());
        assertEquals(1, rapport.nbAvance());
        assertEquals(2, rapport.nbRetard());
        assertEquals(5, rapport.nbErreurs());
        assertEquals(17, rapport.cinqPremieresLivraisons().getFirst().numeroLigne());
        assertEquals(7, rapport.cinqDernieresLivraisons().getLast().numeroLigne());
        assertEquals("Paris", rapport.top10Villes().get(0).ville());
        assertEquals(20, rapport.top10Villes().get(0).totalCadeaux());
        assertEquals("Lille", rapport.top10Villes().get(3).ville());
        assertEquals("Montréal", rapport.top10Villes().get(4).ville());
    }
    }
}
