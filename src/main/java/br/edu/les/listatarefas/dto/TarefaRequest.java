package br.edu.les.listatarefas.dto;

import java.time.LocalDate;

public record TarefaRequest(
        String id,
        String titulo,
        String status,
        Boolean prioridade,
        LocalDate dataLimite) {
}
