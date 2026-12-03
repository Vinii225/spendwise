package backend;

import backend.dto.OrcamentoCategoriaResumo;
import backend.model.Categoria;
import backend.model.Conta;
import backend.model.Correntista;
import backend.model.Movimento;
import backend.model.NaturezaCategoria;
import backend.model.Papel;
import backend.model.TipoConta;
import backend.model.Transacao;
import backend.repository.CategoriaRepository;
import backend.repository.ContaRepository;
import backend.repository.CorrentistaRepository;
import backend.repository.OrcamentoQuery;
import backend.repository.TransacaoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class OrcamentoQueryTest {

    @Autowired
    private OrcamentoQuery orcamentoQuery;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private CorrentistaRepository correntistaRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private TransacaoRepository transacaoRepository;

    @Test
    void agregaValoresPorCategoriaEMesECalculaTotalAnual() {
        Categoria categoria = salvarCategoria("Categoria orçamento", NaturezaCategoria.SAIDA, 1);
        Conta conta = salvarConta();
        salvarTransacao(conta, categoria, LocalDate.of(2026, 1, 10), Movimento.D, "100.00");
        salvarTransacao(conta, categoria, LocalDate.of(2026, 3, 10), Movimento.C, "25.00");
        salvarTransacao(conta, categoria, LocalDate.of(2025, 3, 10), Movimento.D, "50.00");

        OrcamentoCategoriaResumo resumo = orcamentoQuery.buscarPorAno(2026).stream()
                .filter(item -> item.getCategoriaId().equals(categoria.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(resumo.getValorMes(1)).isEqualByComparingTo("-100.00");
        assertThat(resumo.getValorMes(2)).isEqualByComparingTo("0.00");
        assertThat(resumo.getValorMes(3)).isEqualByComparingTo("25.00");
        assertThat(resumo.getTotal()).isEqualByComparingTo("-75.00");
    }

    @Test
    void retornaZerosParaCategoriaSemTransacoesNoAno() {
        Categoria categoria = salvarCategoria("Categoria sem transações", NaturezaCategoria.ENTRADA, 1);

        OrcamentoCategoriaResumo resumo = orcamentoQuery.buscarPorAno(2026).stream()
                .filter(item -> item.getCategoriaId().equals(categoria.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(resumo.getValorMes(1)).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(resumo.getValorMes(12)).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(resumo.getTotal()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    private Categoria salvarCategoria(String nome, NaturezaCategoria natureza, int ordem) {
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setNatureza(natureza);
        categoria.setOrdem(ordem);
        categoria.setAtivo(true);
        return categoriaRepository.save(categoria);
    }

    private Conta salvarConta() {
        Correntista correntista = new Correntista();
        correntista.setNome("Usuário do orçamento");
        correntista.setLogin("orcamento-query-user");
        correntista.setSenha("123");
        correntista.setPapel(Papel.CORRENTISTA);
        correntista.setBloqueado(false);
        correntista = correntistaRepository.save(correntista);

        Conta conta = new Conta();
        conta.setNumero("ORC-001");
        conta.setDescricao("Conta do teste de orçamento");
        conta.setTipo(TipoConta.CORRENTE);
        conta.setCorrentista(correntista);
        return contaRepository.save(conta);
    }

    private void salvarTransacao(Conta conta, Categoria categoria, LocalDate data,
            Movimento movimento, String valor) {
        Transacao transacao = new Transacao();
        transacao.setConta(conta);
        transacao.setCategoria(categoria);
        transacao.setData(data);
        transacao.setDescricao("Movimento de teste");
        transacao.setMovimento(movimento);
        transacao.setValor(new BigDecimal(valor));
        transacaoRepository.save(transacao);
    }
}
