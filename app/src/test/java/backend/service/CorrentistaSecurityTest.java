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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CorrentistaSecurityTest {

    @Mock
    private CorrentistaRepository correntistaRepository;

    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Test
    void cadastroArmazenaSenhaComHash() {
        when(correntistaRepository.existsByLogin("novo.usuario")).thenReturn(false);
        when(correntistaRepository.save(any(Correntista.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CorrentistaService correntistaService = new CorrentistaService(correntistaRepository, passwordEncoder);
        CorrentistaForm form = new CorrentistaForm();
        form.setNome("Novo Usuário");
        form.setLogin("novo.usuario");
        form.setSenha("senha-segura");

        Correntista criado = correntistaService.criar(form);

        assertThat(criado.getSenha()).startsWith("{bcrypt}");
        assertThat(passwordEncoder.matches("senha-segura", criado.getSenha())).isTrue();
    }

    @Test
    void primeiroLoginConverteSenhaLegadaEmHash() {
        Correntista legado = new Correntista();
        legado.setNome("Admin");
        legado.setLogin("admin");
        legado.setSenha("admin123");
        legado.setPapel(Papel.ADMINISTRADOR);
        when(correntistaRepository.findByLogin("admin")).thenReturn(Optional.of(legado));
        when(correntistaRepository.save(any(Correntista.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CorrentistaUserDetailsService userDetailsService =
                new CorrentistaUserDetailsService(correntistaRepository);
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        provider.setUserDetailsPasswordService(userDetailsService);

        var authentication = provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("admin", "admin123")
        );

        assertThat(authentication.getAuthorities())
                .extracting("authority")
                .contains("ROLE_ADMINISTRADOR");
        assertThat(legado.getSenha()).startsWith("{bcrypt}");
        assertThat(passwordEncoder.matches("admin123", legado.getSenha())).isTrue();
        verify(correntistaRepository).save(legado);
    }
}
