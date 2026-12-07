package com.example.trgovinazurami;

// Razred, ki predstavlja eno uro v trgovini
public class Ura {

    private final String ime;
    private final String opis;
    private final double cena;

    public Ura(String ime, String opis, double cena) {
        this.ime = ime;
        this.opis = opis;
        this.cena = cena;
    }

    public String getIme() {
        return ime;
    }

    public String getOpis() {
        return opis;
    }

    public double getCena() {
        return cena;
    }
}
