package backend.dto;

import backend.model.NaturezaCategoria;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoriaForm {

    private String nome;
    private boolean ativo = true;
    private NaturezaCategoria natureza;
    private Integer ordem;
}
