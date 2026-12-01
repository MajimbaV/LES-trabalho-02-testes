package br.edu.les.listatarefas.dto;

public record TarefaRequest(String id, String titulo, String status, Boolean prioridade) {
}
