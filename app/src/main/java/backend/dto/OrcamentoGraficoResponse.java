package backend.dto;

import backend.model.NaturezaCategoria;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

public record OrcamentoGraficoResponse(
        Long categoriaId,
        String categoriaNome,
        NaturezaCategoria natureza,
        List<BigDecimal> valoresMensais,
        BigDecimal total) {

    public static OrcamentoGraficoResponse from(OrcamentoCategoriaResumo resumo) {
        List<BigDecimal> valoresMensais = IntStream.rangeClosed(1, 12)
                .mapToObj(resumo::getValorMes)
                .toList();

        return new OrcamentoGraficoResponse(
                resumo.getCategoriaId(),
                resumo.getCategoriaNome(),
                resumo.getNatureza(),
                valoresMensais,
                resumo.getTotal());
    }
}
