package backend.security;

import backend.model.Comentario;
import backend.model.Conta;
import backend.model.CorrentistaUserDetails;
import backend.model.Transacao;
import backend.repository.ComentarioRepository;
import backend.repository.ContaRepository;
import backend.repository.TransacaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("resourceAuthorization")
public class ResourceAuthorizationService {

    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;
    private final ComentarioRepository comentarioRepository;

    public ResourceAuthorizationService(
            ContaRepository contaRepository,
            TransacaoRepository transacaoRepository,
            ComentarioRepository comentarioRepository) {
        this.contaRepository = contaRepository;
        this.transacaoRepository = transacaoRepository;
        this.comentarioRepository = comentarioRepository;
    }

    @Transactional(readOnly = true)
    public Page<Conta> listarContasVisiveis(Authentication authentication, Pageable pageable) {
        if (!isAuthenticatedCorrentista(authentication)) {
            throw new AccessDeniedException("Acesso negado.");
        }

        if (isAdministrador(authentication)) {
            return contaRepository.findAll(pageable);
        }

        CorrentistaUserDetails userDetails = (CorrentistaUserDetails) authentication.getPrincipal();
        return contaRepository.findByCorrentistaId(userDetails.getCorrentista().getId(), pageable);
    }

    @Transactional(readOnly = true)
    public boolean canAccessConta(Long contaId, Authentication authentication) {
        return contaRepository.findById(contaId)
                .map(conta -> canAccess(conta.getCorrentista().getId(), authentication))
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean canAccessTransacao(Long transacaoId, Authentication authentication) {
        return transacaoRepository.findById(transacaoId)
                .map(transacao -> canAccess(
                        transacao.getConta().getCorrentista().getId(),
                        authentication))
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean canAccessComentario(Long comentarioId, Authentication authentication) {
        return comentarioRepository.findById(comentarioId)
                .map(comentario -> canAccess(
                        comentario.getTransacao().getConta().getCorrentista().getId(),
                        authentication))
                .orElse(true);
    }

    private boolean canAccess(Long resourceOwnerId, Authentication authentication) {
        if (!isAuthenticatedCorrentista(authentication)) {
            return false;
        }

        if (isAdministrador(authentication)) {
            return true;
        }

        CorrentistaUserDetails userDetails = (CorrentistaUserDetails) authentication.getPrincipal();
        return userDetails.getCorrentista().getId().equals(resourceOwnerId);
    }

    private boolean isAuthenticatedCorrentista(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof CorrentistaUserDetails userDetails
                && userDetails.isEnabled();
    }

    private boolean isAdministrador(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }
}
