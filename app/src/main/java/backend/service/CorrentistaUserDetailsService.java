package backend.service;

import backend.model.Correntista;
import backend.model.CorrentistaUserDetails;
import backend.repository.CorrentistaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CorrentistaUserDetailsService implements UserDetailsService, UserDetailsPasswordService {

    private final CorrentistaRepository correntistaRepository;

    public CorrentistaUserDetailsService(CorrentistaRepository correntistaRepository) {
        this.correntistaRepository = correntistaRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Correntista correntista = correntistaRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
        return new CorrentistaUserDetails(correntista);
    }

    @Override
    public UserDetails updatePassword(UserDetails user, String newPassword) {
        Correntista correntista = correntistaRepository.findByLogin(user.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
        correntista.setSenha(newPassword);
        return new CorrentistaUserDetails(correntistaRepository.save(correntista));
    }
}
