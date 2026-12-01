package br.edu.les.listatarefas.modelo;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tarefas")
public class Tarefa {
    public static final String STATUS_A_FAZER = "A Fazer";
    public static final String STATUS_FAZENDO = "Fazendo";
    public static final String STATUS_FEITA = "Feita";
    public static final String STATUS_CANCELADA = "Cancelada";

    @Id
    private String id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private boolean prioridade;

    private LocalDate dataLimite;

    protected Tarefa() {
    }

    public Tarefa(String id, String titulo, String status, boolean prioridade, LocalDate dataLimite) {
        this.id = id;
        this.titulo = titulo;
        this.status = status;
        this.prioridade = prioridade;
        this.dataLimite = dataLimite;
    }

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isPrioridade() {
        return prioridade;
    }

    public void setPrioridade(boolean prioridade) {
        this.prioridade = prioridade;
    }

    public LocalDate getDataLimite() {
        return dataLimite;
    }

    public void setDataLimite(LocalDate dataLimite) {
        this.dataLimite = dataLimite;
    }
}
