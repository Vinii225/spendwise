package backend.service;

import backend.model.Correntista;
import backend.repository.CorrentistaRepository;
import org.springframework.stereotype.Service;
import backend.dto.CorrentistaForm;
import backend.model.Papel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class CorrentistaService {

    private final CorrentistaRepository correntistaRepository;
    private final PasswordEncoder passwordEncoder;
    private final String senhaInexistente;

    public CorrentistaService(CorrentistaRepository correntistaRepository,
            PasswordEncoder passwordEncoder) {
        this.correntistaRepository = correntistaRepository;
        this.passwordEncoder = passwordEncoder;
        this.senhaInexistente = passwordEncoder.encode("senha-inexistente");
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
            passwordEncoder.matches(senha, senhaInexistente);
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

}
