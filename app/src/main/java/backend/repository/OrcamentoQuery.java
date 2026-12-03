package backend.repository;

import backend.dto.OrcamentoCategoriaResumo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class OrcamentoQuery {

    @PersistenceContext
    private EntityManager entityManager;

    public List<OrcamentoCategoriaResumo> buscarPorAno(int ano) {
        List<Object[]> linhas = entityManager.createQuery("""
                select c.id, c.nome, c.natureza, c.ordem, month(t.data),
                       coalesce(sum(case when t.movimento = backend.model.Movimento.C
                                         then t.valor else -t.valor end), 0)
                from Categoria c
                left join Transacao t on t.categoria = c and year(t.data) = :ano
                group by c.id, c.nome, c.natureza, c.ordem, month(t.data)
                order by case
                    when c.natureza = backend.model.NaturezaCategoria.ENTRADA then 0
                    when c.natureza = backend.model.NaturezaCategoria.SAIDA then 1
                    else 2
                end, c.ordem, c.nome, month(t.data)
                """, Object[].class)
                .setParameter("ano", ano)
                .getResultList();

        Map<Long, OrcamentoCategoriaResumo> resumos = new LinkedHashMap<>();
        for (Object[] linha : linhas) {
            Long categoriaId = (Long) linha[0];
            OrcamentoCategoriaResumo resumo = resumos.computeIfAbsent(categoriaId,
                    id -> new OrcamentoCategoriaResumo(
                            id,
                            (String) linha[1],
                            (backend.model.NaturezaCategoria) linha[2],
                            (Integer) linha[3]));

            Number mes = (Number) linha[4];
            if (mes != null) {
                resumo.adicionarValorMes(mes.intValue(), (BigDecimal) linha[5]);
            }
        }
        return List.copyOf(resumos.values());
    }
}
