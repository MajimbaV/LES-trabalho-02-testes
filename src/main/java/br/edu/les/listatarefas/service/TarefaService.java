package br.edu.les.listatarefas.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import br.edu.les.listatarefas.dto.PrioridadeRequest;
import br.edu.les.listatarefas.dto.TarefaRequest;
import br.edu.les.listatarefas.modelo.Tarefa;
import br.edu.les.listatarefas.repository.TarefaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TarefaService {
    private static final Set<String> STATUS_VALIDOS = Set.of(
            Tarefa.STATUS_A_FAZER,
            Tarefa.STATUS_FAZENDO,
            Tarefa.STATUS_FEITA,
            Tarefa.STATUS_CANCELADA);

    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Tarefa> listar(
            String id,
            String titulo,
            String status,
            Boolean prioridade,
            LocalDate dataLimiteDe,
            LocalDate dataLimiteAte) {
        validarStatusOpcional(status);
        if (dataLimiteDe != null && dataLimiteAte != null && dataLimiteDe.isAfter(dataLimiteAte)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A data inicial não pode ser posterior à data final");
        }
        return repository.pesquisar(
                textoOuNulo(id), textoOuNulo(titulo), status, prioridade, dataLimiteDe, dataLimiteAte);
    }

    @Transactional(readOnly = true)
    public List<Tarefa> listarFinalizadas() {
        return repository.findByStatus(Tarefa.STATUS_FEITA);
    }

    @Transactional(readOnly = true)
    public Tarefa buscar(String id) {
        if (id == null || id.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um ID válido");
        }

        return repository.findById(id)
                .orElseThrow(() -> naoEncontrada(id));
    }

    public Tarefa criar(TarefaRequest request) {
        if (request.titulo() == null || request.titulo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O título é obrigatório");
        }
        String status = request.status() == null ? Tarefa.STATUS_A_FAZER : request.status();
        validarStatus(status);
        String id = request.id() == null || request.id().isBlank()
                ? UUID.randomUUID().toString()
                : request.id().trim();
        if (repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma tarefa com esse ID");
        }
        return repository.save(new Tarefa(
                id,
                request.titulo().trim(),
                status,
                Boolean.TRUE.equals(request.prioridade()),
                request.dataLimite()));
    }

    public Tarefa atualizar(String id, TarefaRequest request) {
        Tarefa tarefa = buscar(id);
        if (request.titulo() != null) {
            if (request.titulo().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O título não pode ser vazio");
            }
            tarefa.setTitulo(request.titulo().trim());
        }
        if (request.status() != null) {
            validarStatus(request.status());
            tarefa.setStatus(request.status());
        }
        if (request.prioridade() != null) {
            tarefa.setPrioridade(request.prioridade());
        }
        if (request.dataLimite() != null) {
            tarefa.setDataLimite(request.dataLimite());
        }
        return repository.save(tarefa);
    }

    public Tarefa definirPrioridade(String id, PrioridadeRequest request) {
        if (request.prioridade() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o valor de prioridade");
        }
        if (id == null || id.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um ID válido");
        }

        Tarefa tarefa = buscar(id);
        tarefa.setPrioridade(request.prioridade());
        return repository.save(tarefa);
    }

    public Tarefa cancelar(String id) {
        if (id == null || id.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um ID válido");
        }

        Tarefa tarefa = buscar(id);
        tarefa.setStatus(Tarefa.STATUS_CANCELADA);
        return repository.save(tarefa);
    }

    public Tarefa finalizar(String id) {
        if (id == null || id.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um ID válido");
        }

        Tarefa tarefa = buscar(id);
        tarefa.setStatus(Tarefa.STATUS_FEITA);
        return repository.save(tarefa);
    }

    public void excluir(String id) {
        repository.delete(buscar(id));
    }

    private static String textoOuNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private static void validarStatusOpcional(String status) {
        if (status != null && !status.isBlank()) {
            validarStatus(status);
        }
    }

    private static void validarStatus(String status) {
        if (!STATUS_VALIDOS.contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status inválido. Use: A Fazer, Fazendo, Feita ou Cancelada");
        }
    }

    private static ResponseStatusException naoEncontrada(String id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarefa não encontrada: " + id);
    }
}
