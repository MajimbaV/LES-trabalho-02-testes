package br.edu.les.listatarefas;

public record TarefaRequest(String id, String titulo, String status, Boolean prioridade) {
}
