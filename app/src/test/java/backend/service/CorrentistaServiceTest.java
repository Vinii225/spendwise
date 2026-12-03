package backend.service;

import backend.dto.CorrentistaForm;
import backend.model.Correntista;
import backend.model.Papel;
import backend.repository.CorrentistaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CorrentistaServiceTest {

    @Mock
    private CorrentistaRepository correntistaRepository;

    private BCryptPasswordEncoder passwordEncoder;
    private CorrentistaService correntistaService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        correntistaService = new CorrentistaService(correntistaRepository, passwordEncoder);
    }

    @Test
    void deveSalvarSenhaComoHashBCrypt() {
        CorrentistaForm form = new CorrentistaForm();
        form.setNome("Usuário Teste");
        form.setLogin("usuario.teste");
        form.setSenha("segredo123");
        given(correntistaRepository.save(any(Correntista.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        Correntista salvo = correntistaService.criar(form);

        assertThat(salvo.getSenha()).startsWith("$2");
        assertThat(salvo.getSenha()).isNotEqualTo("segredo123");
        assertThat(passwordEncoder.matches("segredo123", salvo.getSenha())).isTrue();
    }

    @Test
    void deveAutenticarComparandoSenhaComHash() {
        Correntista correntista = new Correntista();
        correntista.setLogin("usuario.teste");
        correntista.setSenha(passwordEncoder.encode("segredo123"));
        given(correntistaRepository.findByLogin("usuario.teste"))
                .willReturn(Optional.of(correntista));

        assertThat(correntistaService.autenticar("usuario.teste", "segredo123"))
                .isSameAs(correntista);
        assertThat(correntistaService.autenticar("usuario.teste", "incorreta"))
                .isNull();
    }

    @Test
    void deveBloquearECancelarBloqueioDeCorrentista() {
        Correntista correntista = new Correntista();
        correntista.setId(7L);
        correntista.setPapel(Papel.CORRENTISTA);
        given(correntistaRepository.findById(7L)).willReturn(Optional.of(correntista));

        correntistaService.bloquear(7L);
        assertThat(correntista.isBloqueado()).isTrue();
        verify(correntistaRepository).save(correntista);

        correntistaService.desbloquear(7L);
        assertThat(correntista.isBloqueado()).isFalse();
    }

    @Test
    void naoDevePermitirBloqueioDeAdministradorOuIdInexistente() {
        Correntista administrador = new Correntista();
        administrador.setPapel(Papel.ADMINISTRADOR);
        given(correntistaRepository.findById(7L)).willReturn(Optional.of(administrador));
        given(correntistaRepository.findById(8L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> correntistaService.bloquear(7L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> correntistaService.bloquear(8L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
