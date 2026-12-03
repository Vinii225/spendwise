package backend.controller;

import backend.dto.CategoriaForm;
import backend.model.Categoria;
import backend.model.NaturezaCategoria;
import backend.service.CategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "categoria/list";
    }

    @GetMapping("/nova")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String formularioCriacao(Model model) {
        model.addAttribute("categoriaForm", new CategoriaForm());
        prepararFormulario(model, null);
        return "categoria/form";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String criar(@ModelAttribute("categoriaForm") CategoriaForm form, Model model,
            RedirectAttributes redirectAttributes) {
        try {
            categoriaService.criar(form);
            redirectAttributes.addFlashAttribute("sucesso", "Categoria cadastrada com sucesso.");
            return "redirect:/categorias";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            prepararFormulario(model, null);
            return "categoria/form";
        }
    }

    @GetMapping("/{id}/editar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String formularioEdicao(@PathVariable Long id, Model model) {
        Categoria categoria = categoriaService.buscarPorId(id);
        CategoriaForm form = new CategoriaForm();
        form.setNome(categoria.getNome());
        form.setAtivo(categoria.isAtivo());
        form.setNatureza(categoria.getNatureza());
        form.setOrdem(categoria.getOrdem());

        model.addAttribute("categoriaForm", form);
        prepararFormulario(model, categoria);
        return "categoria/form";
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String editar(@PathVariable Long id,
            @ModelAttribute("categoriaForm") CategoriaForm form, Model model,
            RedirectAttributes redirectAttributes) {
        try {
            categoriaService.editar(id, form);
            redirectAttributes.addFlashAttribute("sucesso", "Categoria atualizada com sucesso.");
            return "redirect:/categorias";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            prepararFormulario(model, categoriaComId(id));
            return "categoria/form";
        }
    }

    private void prepararFormulario(Model model, Categoria categoria) {
        model.addAttribute("categoria", categoria);
        model.addAttribute("naturezas", NaturezaCategoria.values());
    }

    private Categoria categoriaComId(Long id) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        return categoria;
    }
}
