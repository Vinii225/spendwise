package backend.security;

import backend.model.CorrentistaUserDetails;
import backend.repository.CorrentistaRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class BloqueadoAuthenticationFilter extends OncePerRequestFilter {

    private final CorrentistaRepository correntistaRepository;

    public BloqueadoAuthenticationFilter(CorrentistaRepository correntistaRepository) {
        this.correntistaRepository = correntistaRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof CorrentistaUserDetails userDetails) {
            boolean bloqueado = correntistaRepository.findByLogin(userDetails.getUsername())
                    .map(correntista -> correntista.isBloqueado())
                    .orElse(true);

            if (bloqueado) {
                SecurityContextHolder.clearContext();
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                response.sendRedirect(request.getContextPath() + "/auth?bloqueado=true");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
