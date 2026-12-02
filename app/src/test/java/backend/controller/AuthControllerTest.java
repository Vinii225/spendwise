package backend.controller;

import backend.model.Correntista;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.authentication.UsernamePasswordAuthenticationToken.unauthenticated;

class AuthControllerTest {

    @Test
    void loginBloqueadoRecebeMensagemEspecifica() {
        AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
        SecurityContextRepository securityContextRepository = mock(SecurityContextRepository.class);
        when(authenticationManager.authenticate(unauthenticated("joao", "senha")))
                .thenThrow(new LockedException("Conta bloqueada"));
        AuthController controller = new AuthController(authenticationManager, securityContextRepository);
        Correntista form = new Correntista();
        form.setLogin("joao");
        form.setSenha("senha");
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String view = controller.autenticar(
                form,
                new MockHttpSession(),
                new MockHttpServletRequest(),
                new MockHttpServletResponse(),
                redirectAttributes);

        assertThat(view).isEqualTo("redirect:/auth");
        assertThat(redirectAttributes.getFlashAttributes().get("erro"))
                .isEqualTo("Sua conta foi bloqueada. Procure um administrador.");
    }

    @Test
    void credenciaisInvalidasContinuamComMensagemGenerica() {
        AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
        SecurityContextRepository securityContextRepository = mock(SecurityContextRepository.class);
        when(authenticationManager.authenticate(unauthenticated("joao", "errada")))
                .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Inválida"));
        AuthController controller = new AuthController(authenticationManager, securityContextRepository);
        Correntista form = new Correntista();
        form.setLogin("joao");
        form.setSenha("errada");
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        controller.autenticar(
                form,
                new MockHttpSession(),
                new MockHttpServletRequest(),
                new MockHttpServletResponse(),
                redirectAttributes);

        assertThat(redirectAttributes.getFlashAttributes().get("erro"))
                .isEqualTo("Login ou senha inválidos.");
    }
}
