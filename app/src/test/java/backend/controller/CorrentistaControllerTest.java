package backend.controller;

import backend.config.SecurityConfig;
import backend.model.Correntista;
import backend.repository.CorrentistaRepository;
import backend.service.CorrentistaService;
import backend.service.CorrentistaUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CorrentistaController.class)
@Import(SecurityConfig.class)
class CorrentistaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CorrentistaService correntistaService;

    @MockitoBean
    private CorrentistaRepository correntistaRepository;

    @MockitoBean
    private CorrentistaUserDetailsService correntistaUserDetailsService;

    @Test
    void administradorPodeBloquearCorrentista() throws Exception {
        Correntista bloqueado = new Correntista();
        bloqueado.setBloqueado(true);
        given(correntistaService.bloquear(7L)).willReturn(bloqueado);

        mockMvc.perform(post("/correntistas/7/bloquear")
                        .with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/correntistas"))
                .andExpect(flash().attribute("sucesso", "Correntista bloqueado com sucesso."));

        verify(correntistaService).bloquear(7L);
    }

    @Test
    void correntistaNaoPodeExecutarBloqueio() throws Exception {
        mockMvc.perform(post("/correntistas/7/bloquear")
                        .with(user("correntista").roles("CORRENTISTA")))
                .andExpect(status().isForbidden());

        verify(correntistaService, never()).bloquear(7L);
    }

    @Test
    void administradorPodeDesbloquearCorrentista() throws Exception {
        Correntista desbloqueado = new Correntista();
        desbloqueado.setBloqueado(false);
        given(correntistaService.desbloquear(7L)).willReturn(desbloqueado);

        mockMvc.perform(post("/correntistas/7/desbloquear")
                        .with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/correntistas"))
                .andExpect(flash().attribute("sucesso", "Correntista desbloqueado com sucesso."));

        verify(correntistaService).desbloquear(7L);
    }

    @Test
    void correntistaNaoPodeExecutarDesbloqueio() throws Exception {
        mockMvc.perform(post("/correntistas/7/desbloquear")
                        .with(user("correntista").roles("CORRENTISTA")))
                .andExpect(status().isForbidden());

        verify(correntistaService, never()).desbloquear(7L);
    }
}
