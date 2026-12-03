package backend.repository;

import backend.dto.OrcamentoCategoriaResumo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrcamentoQuery {

    @PersistenceContext
    private EntityManager entityManager;

    public List<OrcamentoCategoriaResumo> buscarPorAno(int ano) {
        return entityManager.createQuery("""
                select new backend.dto.OrcamentoCategoriaResumo(
                    c.id,
                    c.nome,
                    c.natureza,
                    c.ordem,
                    coalesce(sum(case when month(t.data) = 1 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 2 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 3 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 4 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 5 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 6 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 7 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 8 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 9 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 10 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 11 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0),
                    coalesce(sum(case when month(t.data) = 12 then case when t.movimento = backend.model.Movimento.C then t.valor else -t.valor end else 0 end), 0)
                )
                from Categoria c
                left join Transacao t on t.categoria = c and year(t.data) = :ano
                group by c.id, c.nome, c.natureza, c.ordem
                order by case
                    when c.natureza = backend.model.NaturezaCategoria.ENTRADA then 0
                    when c.natureza = backend.model.NaturezaCategoria.SAIDA then 1
                    else 2
                end, c.ordem, c.nome
                """, OrcamentoCategoriaResumo.class)
                .setParameter("ano", ano)
                .getResultList();
    }
}
