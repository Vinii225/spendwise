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

    public CorrentistaService(
            CorrentistaRepository correntistaRepository,
            PasswordEncoder passwordEncoder) {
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

    public Correntista bloquear(Long id) {
        return atualizarBloqueio(id, true);
    }

    public Correntista desbloquear(Long id) {
        return atualizarBloqueio(id, false);
    }

    private Correntista atualizarBloqueio(Long id, boolean bloqueado) {
        Correntista correntista = correntistaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Correntista não encontrado."));

        if (correntista.getPapel() != Papel.CORRENTISTA) {
            throw new IllegalArgumentException("Somente correntistas podem ter o acesso alterado.");
        }

        correntista.setBloqueado(bloqueado);
        return correntistaRepository.save(correntista);
    }

}
