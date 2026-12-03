package backend.config;

import backend.model.Correntista;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Adapta a sessão usada pela aplicação para o modelo de autenticação do Spring Security.
 */
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            HttpSession session = request.getSession(false);
            Object usuarioDaSessao = session == null ? null : session.getAttribute("usuario");

            if (usuarioDaSessao instanceof Correntista usuario && !usuario.isBloqueado()) {
                String principal = usuario.getLogin() != null
                        ? usuario.getLogin()
                        : "usuario-" + usuario.getId();
                var authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + usuario.getPapel().name()));
                var authentication = new UsernamePasswordAuthenticationToken(
                        principal, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
