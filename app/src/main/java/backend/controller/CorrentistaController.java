package backend.controller;

import backend.dto.CorrentistaForm;
import org.springframework.ui.Model;
import backend.service.CorrentistaService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;


@Controller
@RequestMapping("/correntistas")
public class CorrentistaController {

    private final CorrentistaService correntistaService;

    public CorrentistaController(CorrentistaService correntistaService) {
        this.correntistaService = correntistaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String listar(@PageableDefault(size = 9, sort = "id") Pageable pageable, Model model) {
        Pageable paginaLimitada = limitarPagina(pageable);
        model.addAttribute("correntistas", correntistaService.listarTodos(paginaLimitada));
        return "correntista/list";
    }

    private Pageable limitarPagina(Pageable pageable) {
        return PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 50),
                Sort.by(Sort.Direction.ASC, "id"));
    }

    @GetMapping("/nova")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String form(Model model) {
        model.addAttribute("correntistaForm", new CorrentistaForm());
        return "correntista/form";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String criar(
            @ModelAttribute("correntistaForm") CorrentistaForm form, Model model,
            RedirectAttributes redirectAttributes) {

        try {
            correntistaService.criar(form);
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return "correntista/form";
        }

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Correntista cadastrado com sucesso."
        );

        return "redirect:/correntistas";
    }

    @PostMapping("/{id}/bloquear")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String bloquear(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return atualizarBloqueio(id, true, redirectAttributes);
    }

    @PostMapping("/{id}/desbloquear")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String desbloquear(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return atualizarBloqueio(id, false, redirectAttributes);
    }

    private String atualizarBloqueio(Long id, boolean bloquear, RedirectAttributes redirectAttributes) {
        try {
            if (bloquear) {
                correntistaService.bloquear(id);
            } else {
                correntistaService.desbloquear(id);
            }
            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    bloquear ? "Correntista bloqueado com sucesso." : "Correntista desbloqueado com sucesso."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/correntistas";
    }

}
