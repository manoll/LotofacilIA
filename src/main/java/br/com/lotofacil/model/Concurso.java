package br.com.lotofacil.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Concurso {

    private int concurso;
    private LocalDate dataSorteio;
    private List<Integer> dezenas;

    public Concurso() {
        this.dezenas = new ArrayList<>();
    }

    public Concurso(int concurso, LocalDate dataSorteio, List<Integer> dezenas) {
        this.concurso = concurso;
        this.dataSorteio = dataSorteio;
        this.dezenas = dezenas;
    }

    public int getConcurso() {
        return concurso;
    }

    public void setConcurso(int concurso) {
        this.concurso = concurso;
    }

    public LocalDate getDataSorteio() {
        return dataSorteio;
    }

    public void setDataSorteio(LocalDate dataSorteio) {
        this.dataSorteio = dataSorteio;
    }

    public List<Integer> getDezenas() {
        return dezenas;
    }

    public void setDezenas(List<Integer> dezenas) {
        this.dezenas = dezenas;
    }

    public void adicionarDezena(int dezena) {
        this.dezenas.add(dezena);
    }

    @Override
    public String toString() {
        return "Concurso{" +
                "concurso=" + concurso +
                ", dataSorteio=" + dataSorteio +
                ", dezenas=" + dezenas +
                '}';
    }
}