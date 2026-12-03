package backend.service;

import backend.dto.CategoriaForm;
import backend.model.Categoria;
import backend.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll().stream()
                .sorted(Comparator.comparing(Categoria::getNatureza)
                        .thenComparing(Categoria::getOrdem)
                        .thenComparing(Categoria::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não foi encontrada."));
    }

    public Categoria criar(CategoriaForm form) {
        Categoria categoria = new Categoria();
        aplicarFormulario(categoria, form);
        return categoriaRepository.save(categoria);
    }

    public Categoria editar(Long id, CategoriaForm form) {
        Categoria categoria = buscarPorId(id);
        aplicarFormulario(categoria, form);
        return categoriaRepository.save(categoria);
    }

    private void aplicarFormulario(Categoria categoria, CategoriaForm form) {
        validar(form);
        categoria.setNome(form.getNome().trim());
        categoria.setAtivo(form.isAtivo());
        categoria.setNatureza(form.getNatureza());
        categoria.setOrdem(form.getOrdem());
    }

    private void validar(CategoriaForm form) {
        if (form.getNome() == null || form.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome da categoria.");
        }
        if (form.getNome().trim().length() > 100) {
            throw new IllegalArgumentException("O nome deve ter no máximo 100 caracteres.");
        }
        if (form.getNatureza() == null) {
            throw new IllegalArgumentException("Informe a natureza da categoria.");
        }
        if (form.getOrdem() == null || form.getOrdem() < 1) {
            throw new IllegalArgumentException("A ordem deve ser maior ou igual a 1.");
        }
    }
}
