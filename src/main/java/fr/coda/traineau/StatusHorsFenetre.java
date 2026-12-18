package fr.coda.traineau;

public enum StatusHorsFenetre {
    AVANCE("avance"),
    RETARD("retard");

    private final String libelle;

    StatusHorsFenetre(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
