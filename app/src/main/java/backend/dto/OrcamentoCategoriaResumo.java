package backend.dto;

import backend.model.NaturezaCategoria;

import java.math.BigDecimal;

public class OrcamentoCategoriaResumo {

    private final Long categoriaId;
    private final String categoriaNome;
    private final NaturezaCategoria natureza;
    private final Integer ordem;
    private final BigDecimal[] valoresMensais;

    public OrcamentoCategoriaResumo(Long categoriaId, String categoriaNome,
            NaturezaCategoria natureza, Integer ordem,
            BigDecimal janeiro, BigDecimal fevereiro, BigDecimal marco,
            BigDecimal abril, BigDecimal maio, BigDecimal junho,
            BigDecimal julho, BigDecimal agosto, BigDecimal setembro,
            BigDecimal outubro, BigDecimal novembro, BigDecimal dezembro) {
        this.categoriaId = categoriaId;
        this.categoriaNome = categoriaNome;
        this.natureza = natureza;
        this.ordem = ordem;
        this.valoresMensais = new BigDecimal[]{
                janeiro, fevereiro, marco, abril, maio, junho,
                julho, agosto, setembro, outubro, novembro, dezembro
        };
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

    public BigDecimal getValorMes(int mes) {
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12.");
        }
        return valoresMensais[mes - 1];
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal valor : valoresMensais) {
            total = total.add(valor);
        }
        return total;
    }
}
