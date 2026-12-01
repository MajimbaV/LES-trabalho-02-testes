package br.edu.les.listatarefas.repository;

import java.time.LocalDate;
import java.util.List;

import br.edu.les.listatarefas.modelo.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TarefaRepository extends JpaRepository<Tarefa, String> {
    @Query("""
            SELECT t FROM Tarefa t
            WHERE (:id IS NULL OR LOWER(t.id) LIKE LOWER(CONCAT('%', :id, '%')))
              AND (:titulo IS NULL OR LOWER(t.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')))
              AND (:status IS NULL OR t.status = :status)
              AND (:prioridade IS NULL OR t.prioridade = :prioridade)
              AND (:dataLimiteDe IS NULL OR t.dataLimite >= :dataLimiteDe)
              AND (:dataLimiteAte IS NULL OR t.dataLimite <= :dataLimiteAte)
            """)
    List<Tarefa> pesquisar(
            @Param("id") String id,
            @Param("titulo") String titulo,
            @Param("status") String status,
            @Param("prioridade") Boolean prioridade,
            @Param("dataLimiteDe") LocalDate dataLimiteDe,
            @Param("dataLimiteAte") LocalDate dataLimiteAte);

    List<Tarefa> findByStatus(String status);
}
