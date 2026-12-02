package backend.security;

import backend.model.Correntista;
import backend.model.CorrentistaUserDetails;
import backend.model.Papel;
import backend.repository.CorrentistaRepository;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloqueadoAuthenticationFilterTest {

    @Mock
    private CorrentistaRepository correntistaRepository;

    @AfterEach
    void limparSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void bloqueioInvalidaSessaoExistenteERedirecionaParaLogin() throws Exception {
        Correntista usuarioDaSessao = correntista("luana", false);
        Correntista usuarioAtualizado = correntista("luana", true);
        when(correntistaRepository.findByLogin("luana")).thenReturn(Optional.of(usuarioAtualizado));
        autenticar(usuarioDaSessao);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        new BloqueadoAuthenticationFilter(correntistaRepository)
                .doFilter(request, response, filterChain);

        assertThat(response.getRedirectedUrl()).isEqualTo("/auth?bloqueado=true");
        assertThat(session.isInvalid()).isTrue();
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void usuarioAtivoContinuaARequisicao() throws Exception {
        Correntista usuario = correntista("luana", false);
        when(correntistaRepository.findByLogin("luana")).thenReturn(Optional.of(usuario));
        autenticar(usuario);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        new BloqueadoAuthenticationFilter(correntistaRepository)
                .doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    private Correntista correntista(String login, boolean bloqueado) {
        Correntista correntista = new Correntista();
        correntista.setLogin(login);
        correntista.setSenha("{bcrypt}hash");
        correntista.setPapel(Papel.CORRENTISTA);
        correntista.setBloqueado(bloqueado);
        return correntista;
    }

    private void autenticar(Correntista correntista) {
        CorrentistaUserDetails userDetails = new CorrentistaUserDetails(correntista);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        userDetails, null, userDetails.getAuthorities()));
    }
}
