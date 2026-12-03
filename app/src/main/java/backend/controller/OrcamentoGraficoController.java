package backend.controller;

import backend.dto.OrcamentoGraficoResponse;
import backend.repository.OrcamentoQuery;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api/orcamento")
public class OrcamentoGraficoController {

    private final OrcamentoQuery orcamentoQuery;

    public OrcamentoGraficoController(OrcamentoQuery orcamentoQuery) {
        this.orcamentoQuery = orcamentoQuery;
    }

    @GetMapping
    public List<OrcamentoGraficoResponse> consultar(
            @RequestParam(required = false) Integer ano) {
        int anoSelecionado = ano == null ? Year.now().getValue() : ano;

        return orcamentoQuery.buscarPorAno(anoSelecionado).stream()
                .map(OrcamentoGraficoResponse::from)
                .toList();
    }
}
