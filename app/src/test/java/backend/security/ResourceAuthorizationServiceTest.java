package backend.security;

import backend.model.Comentario;
import backend.model.Conta;
import backend.model.Correntista;
import backend.model.CorrentistaUserDetails;
import backend.model.Papel;
import backend.model.Transacao;
import backend.repository.ComentarioRepository;
import backend.repository.ContaRepository;
import backend.repository.TransacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResourceAuthorizationServiceTest {

    @Mock
    private ContaRepository contaRepository;

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private ComentarioRepository comentarioRepository;

    private ResourceAuthorizationService authorizationService;

    @BeforeEach
    void setUp() {
        authorizationService = new ResourceAuthorizationService(
                contaRepository, transacaoRepository, comentarioRepository);
    }

    @Test
    void correntistaSoAcessaPropriaConta() {
        Conta conta = contaDe(1L);
        when(contaRepository.findById(10L)).thenReturn(Optional.of(conta));

        assertThat(authorizationService.canAccessConta(10L, autenticado(1L, Papel.CORRENTISTA))).isTrue();
        assertThat(authorizationService.canAccessConta(10L, autenticado(2L, Papel.CORRENTISTA))).isFalse();
    }

    @Test
    void administradorAcessaContaDeOutroCorrentista() {
        when(contaRepository.findById(10L)).thenReturn(Optional.of(contaDe(1L)));

        assertThat(authorizationService.canAccessConta(10L, autenticado(2L, Papel.ADMINISTRADOR))).isTrue();
    }

    @Test
    void administradorVeTodasAsContas() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Conta> contas = new PageImpl<>(List.of(contaDe(1L)));
        when(contaRepository.findAll(pageable)).thenReturn(contas);

        assertThat(authorizationService.listarContasVisiveis(
                autenticado(2L, Papel.ADMINISTRADOR), pageable)).isSameAs(contas);
        verify(contaRepository).findAll(pageable);
    }

    @Test
    void correntistaVeSomenteAsPropriasContas() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Conta> contas = new PageImpl<>(List.of(contaDe(1L)));
        when(contaRepository.findByCorrentistaId(1L, pageable)).thenReturn(contas);

        assertThat(authorizationService.listarContasVisiveis(
                autenticado(1L, Papel.CORRENTISTA), pageable)).isSameAs(contas);
        verify(contaRepository).findByCorrentistaId(1L, pageable);
    }

    @Test
    void correntistaSoAcessaTransacaoDaPropriaConta() {
        Transacao transacao = new Transacao();
        transacao.setConta(contaDe(1L));
        when(transacaoRepository.findById(20L)).thenReturn(Optional.of(transacao));

        assertThat(authorizationService.canAccessTransacao(20L, autenticado(1L, Papel.CORRENTISTA))).isTrue();
        assertThat(authorizationService.canAccessTransacao(20L, autenticado(2L, Papel.CORRENTISTA))).isFalse();
    }

    @Test
    void correntistaSoAcessaComentarioDaPropriaTransacao() {
        Transacao transacao = new Transacao();
        transacao.setConta(contaDe(1L));
        Comentario comentario = new Comentario();
        comentario.setTransacao(transacao);
        when(comentarioRepository.findById(30L)).thenReturn(Optional.of(comentario));

        assertThat(authorizationService.canAccessComentario(30L, autenticado(1L, Papel.CORRENTISTA))).isTrue();
        assertThat(authorizationService.canAccessComentario(30L, autenticado(2L, Papel.CORRENTISTA))).isFalse();
    }

    @Test
    void recursoInexistentePassaParaControllerRetornarNotFound() {
        when(contaRepository.findById(404L)).thenReturn(Optional.empty());

        assertThat(authorizationService.canAccessConta(404L, autenticado(1L, Papel.CORRENTISTA))).isTrue();
    }

    private Conta contaDe(Long correntistaId) {
        Correntista correntista = new Correntista();
        correntista.setId(correntistaId);
        Conta conta = new Conta();
        conta.setCorrentista(correntista);
        return conta;
    }

    private Authentication autenticado(Long correntistaId, Papel papel) {
        Correntista correntista = new Correntista();
        correntista.setId(correntistaId);
        correntista.setLogin("usuario-" + correntistaId);
        correntista.setPapel(papel);
        correntista.setSenha("{bcrypt}hash");
        CorrentistaUserDetails userDetails = new CorrentistaUserDetails(correntista);
        return UsernamePasswordAuthenticationToken.authenticated(
                userDetails, null, userDetails.getAuthorities());
    }
}
