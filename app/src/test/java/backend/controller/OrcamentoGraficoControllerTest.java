package backend.controller;

import backend.config.SecurityConfig;
import backend.dto.OrcamentoCategoriaResumo;
import backend.model.Correntista;
import backend.model.NaturezaCategoria;
import backend.model.Papel;
import backend.repository.OrcamentoQuery;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrcamentoGraficoController.class)
@Import(SecurityConfig.class)
class OrcamentoGraficoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrcamentoQuery orcamentoQuery;

    @Test
    void deveRetornarValoresMensaisNoFormatoDoGrafico() throws Exception {
        OrcamentoCategoriaResumo resumo = resumoDeTeste();
        resumo.adicionarValorMes(1, new BigDecimal("125.50"));
        given(orcamentoQuery.buscarPorAno(2025)).willReturn(List.of(resumo));

        mockMvc.perform(get("/api/orcamento").param("ano", "2025"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/api/orcamento")
                        .sessionAttr("usuario", usuarioLogado())
                        .param("ano", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].categoriaId").value(1))
                .andExpect(jsonPath("$[0].categoriaNome").value("Alimentação"))
                .andExpect(jsonPath("$[0].natureza").value("SAIDA"))
                .andExpect(jsonPath("$[0].valoresMensais", hasSize(12)))
                .andExpect(jsonPath("$[0].valoresMensais[0]").value(125.50))
                .andExpect(jsonPath("$[0].valoresMensais[1]").value(0.0))
                .andExpect(jsonPath("$[0].total").value(125.50));

        verify(orcamentoQuery).buscarPorAno(2025);
    }

    @Test
    void deveUsarAnoAtualQuandoNaoInformado() throws Exception {
        given(orcamentoQuery.buscarPorAno(org.mockito.ArgumentMatchers.anyInt()))
                .willReturn(List.of());

        mockMvc.perform(get("/api/orcamento")
                        .sessionAttr("usuario", usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(orcamentoQuery).buscarPorAno(java.time.Year.now().getValue());
    }

    private OrcamentoCategoriaResumo resumoDeTeste() {
        return new OrcamentoCategoriaResumo(1L, "Alimentação", NaturezaCategoria.SAIDA, 1);
    }

    private Correntista usuarioLogado() {
        Correntista correntista = new Correntista();
        correntista.setPapel(Papel.CORRENTISTA);
        return correntista;
    }
}
