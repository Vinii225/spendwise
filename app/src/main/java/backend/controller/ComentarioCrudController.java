package backend.controller;

import backend.dto.ComentarioForm;
import backend.model.Comentario;
import backend.model.Transacao;
import backend.repository.TransacaoRepository;
import backend.service.ComentarioService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ComentarioCrudController {

    private final ComentarioService comentarioService;
    private final TransacaoRepository transacaoRepository;

    public ComentarioCrudController(ComentarioService comentarioService,
            TransacaoRepository transacaoRepository) {
        this.comentarioService = comentarioService;
        this.transacaoRepository = transacaoRepository;
    }

    @GetMapping("/transacoes/{id}/comentarios")
    @PreAuthorize("@resourceAuthorization.canAccessTransacao(#p0, authentication)")
    public String listar(@PathVariable Long id, Model model) {
        Transacao transacao = buscarTransacao(id);
        model.addAttribute("transacao", transacao);
        model.addAttribute("comentarios", comentarioService.listarPorTransacao(id));
        return "comentario/list";
    }

    @GetMapping("/transacoes/{id}/comentario")
    @PreAuthorize("@resourceAuthorization.canAccessTransacao(#p0, authentication)")
    public String formularioCriacao(@PathVariable Long id, Model model) {
        Transacao transacao = buscarTransacao(id);
        model.addAttribute("transacao", transacao);
        model.addAttribute("comentarioForm", new ComentarioForm());
        return "comentario/form";
    }

    @PostMapping("/transacoes/{id}/comentario")
    @PreAuthorize("@resourceAuthorization.canAccessTransacao(#p0, authentication)")
    public String criar(@PathVariable Long id, @ModelAttribute("comentarioForm") ComentarioForm form,
            Model model, RedirectAttributes redirectAttributes) {
        Transacao transacao = buscarTransacao(id);
        try {
            comentarioService.criar(transacao, form);
            redirectAttributes.addFlashAttribute("sucesso", "Comentário adicionado com sucesso.");
            return "redirect:/transacoes/" + id + "/comentarios";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("transacao", transacao);
            return "comentario/form";
        }
    }

    @GetMapping("/comentarios/{id}/editar")
    @PreAuthorize("@resourceAuthorization.canAccessComentario(#p0, authentication)")
    public String formularioEdicao(@PathVariable Long id, Model model) {
        Comentario comentario = comentarioService.buscarPorId(id);
        ComentarioForm form = new ComentarioForm();
        form.setTexto(comentario.getTexto());
        model.addAttribute("comentario", comentario);
        model.addAttribute("transacao", comentario.getTransacao());
        model.addAttribute("comentarioForm", form);
        return "comentario/form";
    }

    @PostMapping("/comentarios/{id}")
    @PreAuthorize("@resourceAuthorization.canAccessComentario(#p0, authentication)")
    public String editar(@PathVariable Long id, @ModelAttribute("comentarioForm") ComentarioForm form,
            RedirectAttributes redirectAttributes) {
        Comentario comentario = comentarioService.buscarPorId(id);
        comentarioService.editar(id, form);
        redirectAttributes.addFlashAttribute("sucesso", "Comentário atualizado com sucesso.");
        return "redirect:/transacoes/" + comentario.getTransacao().getId() + "/comentarios";
    }

    @PostMapping("/comentarios/{id}/excluir")
    @PreAuthorize("@resourceAuthorization.canAccessComentario(#p0, authentication)")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Comentario comentario = comentarioService.buscarPorId(id);
        Long transacaoId = comentario.getTransacao().getId();
        comentarioService.excluir(id);
        redirectAttributes.addFlashAttribute("sucesso", "Comentário excluído com sucesso.");
        return "redirect:/transacoes/" + transacaoId + "/comentarios";
    }

    private Transacao buscarTransacao(Long id) {
        return transacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Transação não encontrada."));
    }

}