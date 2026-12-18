package fr.coda.traineau;

public enum Erreur {
    FORMAT("format"),
    HORODATAGE("horodatage"),
    CODE("code"),
    CADEAUX("cadeaux");


    private final String libelle;

    Erreur(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

}
