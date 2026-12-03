package backend.config;

import backend.model.Correntista;
import backend.model.CorrentistaUserDetails;
import backend.repository.CorrentistaRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Adapta a sessão usada pela aplicação para o modelo de autenticação do Spring Security.
 */
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private final CorrentistaRepository correntistaRepository;

    public SessionAuthenticationFilter(CorrentistaRepository correntistaRepository) {
        this.correntistaRepository = correntistaRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Object usuarioDaSessao = session == null ? null : session.getAttribute("usuario");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String login = null;
        if (authentication != null && authentication.getPrincipal() instanceof CorrentistaUserDetails userDetails) {
            login = userDetails.getUsername();
        } else if (usuarioDaSessao instanceof Correntista usuario) {
            login = usuario.getLogin();
        }

        if (login != null && !login.isBlank()) {
            Correntista usuarioAtual;
            if (correntistaRepository != null) {
                usuarioAtual = correntistaRepository.findByLogin(login).orElse(null);
            } else if (authentication != null
                    && authentication.getPrincipal() instanceof CorrentistaUserDetails userDetails) {
                usuarioAtual = userDetails.getCorrentista();
            } else {
                usuarioAtual = (Correntista) usuarioDaSessao;
            }
            if (usuarioAtual == null || usuarioAtual.isBloqueado()) {
                SecurityContextHolder.clearContext();
                if (session != null) {
                    session.invalidate();
                }
                response.sendRedirect(request.getContextPath() + "/auth");
                return;
            }

            var userDetailsAtualizados = new CorrentistaUserDetails(usuarioAtual);
            if (usuarioDaSessao instanceof Correntista) {
                session.setAttribute("usuario", usuarioAtual);
            }
            if (authentication == null || authentication.getPrincipal() instanceof CorrentistaUserDetails) {
                var authenticationAtualizada = new UsernamePasswordAuthenticationToken(
                        userDetailsAtualizados, null, userDetailsAtualizados.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authenticationAtualizada);
            }
        }

        filterChain.doFilter(request, response);
    }
}
