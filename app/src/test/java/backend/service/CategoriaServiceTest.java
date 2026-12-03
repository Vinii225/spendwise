package backend.service;

import backend.dto.CategoriaForm;
import backend.model.Categoria;
import backend.model.NaturezaCategoria;
import backend.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    private CategoriaService categoriaService;

    @BeforeEach
    void setUp() {
        categoriaService = new CategoriaService(categoriaRepository);
    }

    @Test
    void deveCriarCategoriaComDadosValidados() {
        CategoriaForm form = formularioValido();
        given(categoriaRepository.save(any(Categoria.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        Categoria categoria = categoriaService.criar(form);

        assertThat(categoria.getNome()).isEqualTo("Alimentação");
        assertThat(categoria.getNatureza()).isEqualTo(NaturezaCategoria.SAIDA);
        assertThat(categoria.getOrdem()).isEqualTo(2);
        assertThat(categoria.isAtivo()).isTrue();
    }

    @Test
    void deveEditarCategoriaExistente() {
        Categoria existente = new Categoria();
        existente.setId(10L);
        existente.setNome("Antigo");
        given(categoriaRepository.findById(10L)).willReturn(Optional.of(existente));
        given(categoriaRepository.save(existente)).willReturn(existente);

        Categoria atualizada = categoriaService.editar(10L, formularioValido());

        assertThat(atualizada.getNome()).isEqualTo("Alimentação");
        assertThat(atualizada.getNatureza()).isEqualTo(NaturezaCategoria.SAIDA);
    }

    @Test
    void deveRejeitarOrdemInvalida() {
        CategoriaForm form = formularioValido();
        form.setOrdem(0);

        assertThatThrownBy(() -> categoriaService.criar(form))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ordem");
    }

    private CategoriaForm formularioValido() {
        CategoriaForm form = new CategoriaForm();
        form.setNome("  Alimentação  ");
        form.setAtivo(true);
        form.setNatureza(NaturezaCategoria.SAIDA);
        form.setOrdem(2);
        return form;
    }
}
