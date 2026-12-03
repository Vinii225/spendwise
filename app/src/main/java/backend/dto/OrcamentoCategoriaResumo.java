package backend.dto;

import backend.model.NaturezaCategoria;

import java.math.BigDecimal;
import java.util.Arrays;

public class OrcamentoCategoriaResumo {

    private final Long categoriaId;
    private final String categoriaNome;
    private final NaturezaCategoria natureza;
    private final Integer ordem;
    private final BigDecimal[] valoresMensais;

    public OrcamentoCategoriaResumo(Long categoriaId, String categoriaNome,
            NaturezaCategoria natureza, Integer ordem) {
        this.categoriaId = categoriaId;
        this.categoriaNome = categoriaNome;
        this.natureza = natureza;
        this.ordem = ordem;
        this.valoresMensais = new BigDecimal[12];
        Arrays.fill(this.valoresMensais, BigDecimal.ZERO);
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public String getCategoriaNome() {
        return categoriaNome;
    }

    public NaturezaCategoria getNatureza() {
        return natureza;
    }

    public Integer getOrdem() {
        return ordem;
    }

    public void adicionarValorMes(int mes, BigDecimal valor) {
        validarMes(mes);
        valoresMensais[mes - 1] = valor == null ? BigDecimal.ZERO : valor;
    }

    public BigDecimal getValorMes(int mes) {
        validarMes(mes);
        return valoresMensais[mes - 1];
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal valor : valoresMensais) {
            total = total.add(valor);
        }
        return total;
    }

    private void validarMes(int mes) {
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12.");
        }
    }
}
