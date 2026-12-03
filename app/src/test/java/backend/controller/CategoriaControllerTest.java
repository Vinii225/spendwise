package backend.controller;

import backend.config.SecurityConfig;
import backend.dto.CategoriaForm;
import backend.model.Categoria;
import backend.model.Correntista;
import backend.model.NaturezaCategoria;
import backend.model.Papel;
import backend.service.CategoriaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest({CategoriaController.class, AcessoNegadoController.class})
@Import(SecurityConfig.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService categoriaService;

    @Test
    void usuarioNaoAutenticadoDeveSerRedirecionadoAoLogin() throws Exception {
        mockMvc.perform(get("/categorias"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth"));
    }

    @Test
    void correntistaNaoPodeAcessarCategorias() throws Exception {
        mockMvc.perform(get("/categorias").sessionAttr("usuario", usuario(Papel.CORRENTISTA)))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acesso-negado"));
    }

    @Test
    void administradorDeveListarCategorias() throws Exception {
        given(categoriaService.listarTodas()).willReturn(List.of(categoria(1L)));

        mockMvc.perform(get("/categorias").sessionAttr("usuario", usuario(Papel.ADMINISTRADOR)))
                .andExpect(status().isOk())
                .andExpect(view().name("categoria/list"))
                .andExpect(model().attributeExists("categorias"));
    }

    @Test
    void administradorDeveCriarCategoria() throws Exception {
        mockMvc.perform(post("/categorias")
                        .sessionAttr("usuario", usuario(Papel.ADMINISTRADOR))
                        .param("nome", "Alimentação")
                        .param("natureza", "SAIDA")
                        .param("ordem", "1")
                        .param("ativo", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categorias"));

        verify(categoriaService).criar(any(CategoriaForm.class));
    }

    @Test
    void administradorDeveAbrirEdicaoComDadosAtuais() throws Exception {
        given(categoriaService.buscarPorId(1L)).willReturn(categoria(1L));

        mockMvc.perform(get("/categorias/1/editar")
                        .sessionAttr("usuario", usuario(Papel.ADMINISTRADOR)))
                .andExpect(status().isOk())
                .andExpect(view().name("categoria/form"))
                .andExpect(model().attributeExists("categoria", "categoriaForm", "naturezas"));
    }

    @Test
    void paginaDeAcessoNegadoDeveSerPublica() throws Exception {
        mockMvc.perform(get("/acesso-negado"))
                .andExpect(status().isOk())
                .andExpect(view().name("paginas/acessoNegado"));
    }

    private Correntista usuario(Papel papel) {
        Correntista usuario = new Correntista();
        usuario.setId(1L);
        usuario.setLogin("teste");
        usuario.setPapel(papel);
        return usuario;
    }

    private Categoria categoria(Long id) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome("Alimentação");
        categoria.setNatureza(NaturezaCategoria.SAIDA);
        categoria.setOrdem(1);
        categoria.setAtivo(true);
        return categoria;
    }
}
