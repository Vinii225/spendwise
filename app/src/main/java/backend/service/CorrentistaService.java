package backend.service;

import backend.model.Correntista;
import backend.repository.CorrentistaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import backend.dto.CorrentistaForm;
import backend.model.Papel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class CorrentistaService {

    private final CorrentistaRepository correntistaRepository;
    private final PasswordEncoder passwordEncoder;

    public CorrentistaService(CorrentistaRepository correntistaRepository, PasswordEncoder passwordEncoder) {

        this.correntistaRepository = correntistaRepository;
        this.passwordEncoder = passwordEncoder;

    }

    public Page<Correntista> listarTodos(Pageable pageable) {
        return correntistaRepository.findAll(pageable);
    }

    public Correntista criar(CorrentistaForm form) {
        if (correntistaRepository.existsByLogin(form.getLogin())) {
            throw new IllegalArgumentException("Este login já está cadastrado.");
        }

        Correntista correntista = new Correntista();

        correntista.setNome(form.getNome());
        correntista.setLogin(form.getLogin());
        correntista.setSenha(passwordEncoder.encode(form.getSenha()));

        correntista.setPapel(Papel.CORRENTISTA);
        correntista.setBloqueado(false);

        return correntistaRepository.save(correntista);
    }

    public Correntista autenticar(String login, String senha) {

        Correntista correntista = correntistaRepository
                .findByLogin(login)
                .orElse(null);

        if (correntista == null) {
            return null;
        }

        if (!passwordEncoder.matches(senha, correntista.getSenha())) {
            return null;
        }

        if (correntista.isBloqueado()) {
            return null;
        }

        return correntista;
    }

    public void bloquear(Long id) {
        atualizarBloqueio(id, true);
    }

    public void desbloquear(Long id) {
        atualizarBloqueio(id, false);
    }

    private void atualizarBloqueio(Long id, boolean bloqueado) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Correntista inválido.");
        }

        Correntista correntista = correntistaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Correntista não encontrado."));
        if (correntista.getPapel() != Papel.CORRENTISTA) {
            throw new IllegalArgumentException("Somente correntistas podem ser bloqueados.");
        }

        correntista.setBloqueado(bloqueado);
        correntistaRepository.save(correntista);
    }

}
