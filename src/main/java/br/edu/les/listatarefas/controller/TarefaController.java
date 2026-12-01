package br.edu.les.listatarefas.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import br.edu.les.listatarefas.dto.PrioridadeRequest;
import br.edu.les.listatarefas.dto.TarefaRequest;
import br.edu.les.listatarefas.modelo.Tarefa;
import br.edu.les.listatarefas.service.TarefaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tarefas")
public class TarefaController {
    private final TarefaService service;

    public TarefaController(TarefaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Tarefa> listar(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean prioridade,
            @RequestParam(required = false) LocalDate dataLimiteDe,
            @RequestParam(required = false) LocalDate dataLimiteAte) {
        return service.listar(id, titulo, status, prioridade, dataLimiteDe, dataLimiteAte);
    }

    @GetMapping("/finalizadas")
    public List<Tarefa> listarFinalizadas() {
        return service.listarFinalizadas();
    }

    @GetMapping("/{id}")
    public Tarefa buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Tarefa> criar(@RequestBody TarefaRequest request) {
        Tarefa tarefa = service.criar(request);
        return ResponseEntity.created(URI.create("/api/tarefas/" + tarefa.getId())).body(tarefa);
    }

    @PutMapping("/{id}")
    public Tarefa atualizar(@PathVariable String id, @RequestBody TarefaRequest request) {
        return service.atualizar(id, request);
    }

    @PatchMapping("/{id}/prioridade")
    public Tarefa definirPrioridade(
            @PathVariable String id,
            @RequestBody PrioridadeRequest request) {
        return service.definirPrioridade(id, request);
    }

    @PatchMapping("/{id}/cancelar")
    public Tarefa cancelar(@PathVariable String id) {
        return service.cancelar(id);
    }

    @PatchMapping("/{id}/finalizar")
    public Tarefa finalizar(@PathVariable String id) {
        return service.finalizar(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable String id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
