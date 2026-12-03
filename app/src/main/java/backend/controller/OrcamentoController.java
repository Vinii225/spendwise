package backend.controller;

import backend.dto.OrcamentoCategoriaResumo;
import backend.model.NaturezaCategoria;
import backend.repository.OrcamentoQuery;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.Year;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/orcamento")
public class OrcamentoController {

    private static final List<String> MESES = List.of(
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    );

    private final OrcamentoQuery orcamentoQuery;

    public OrcamentoController(OrcamentoQuery orcamentoQuery) {
        this.orcamentoQuery = orcamentoQuery;
    }

    @GetMapping
    public String visualizar(Model model) {
        int ano = Year.now().getValue();
        Map<NaturezaCategoria, List<OrcamentoCategoriaResumo>> categoriasPorNatureza =
                agruparPorNatureza(orcamentoQuery.buscarPorAno(ano));

        model.addAttribute("ano", ano);
        model.addAttribute("meses", MESES);
        model.addAttribute("categoriasPorNatureza", categoriasPorNatureza);
        return "orcamento/list";
    }

    private Map<NaturezaCategoria, List<OrcamentoCategoriaResumo>> agruparPorNatureza(
            List<OrcamentoCategoriaResumo> categorias) {
        Map<NaturezaCategoria, List<OrcamentoCategoriaResumo>> agrupadas =
                new EnumMap<>(NaturezaCategoria.class);

        Arrays.stream(NaturezaCategoria.values()).forEach(natureza -> agrupadas.put(
                natureza,
                categorias.stream()
                        .filter(categoria -> categoria.getNatureza() == natureza)
                        .toList()
        ));

        return agrupadas;
    }
}
