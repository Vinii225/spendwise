package backend.controller;

import backend.model.Correntista;
import backend.model.CorrentistaUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping
    public String login(@RequestParam(defaultValue = "false") boolean bloqueado, Model model) {
        model.addAttribute("loginForm", new Correntista());
        if (bloqueado) {
            model.addAttribute("erro", "Sua conta foi bloqueada. Procure um administrador.");
        }

        return "auth/login";
    }

    @PostMapping
    public String autenticar(
            @ModelAttribute("loginForm") Correntista form,
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) {

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            form.getLogin(),
                            form.getSenha()
                    )
            );
        } catch (AuthenticationException exception) {
            String mensagem = exception instanceof LockedException || exception instanceof DisabledException
                    ? "Sua conta foi bloqueada. Procure um administrador."
                    : "Login ou senha inválidos.";
            redirectAttributes.addFlashAttribute(
                    "erro",
                    mensagem
            );

            return "redirect:/auth";
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        Correntista usuario = ((CorrentistaUserDetails) authentication.getPrincipal()).getCorrentista();
        session.setAttribute("usuario", usuario);

        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();
        SecurityContextHolder.clearContext();

        return "redirect:/auth";
    }
}