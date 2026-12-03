package backend.model;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class CorrentistaUserDetails implements UserDetails {

    private final Correntista correntista;
    private final String encodedPassword;

    public CorrentistaUserDetails(Correntista correntista) {
        this.correntista = correntista;
        this.encodedPassword = senhaComIdDoAlgoritmo(correntista.getSenha());
    }

    private String senhaComIdDoAlgoritmo(String senha) {
        if (senha == null || senha.startsWith("{")) {
            return senha;
        }
        return senha.startsWith("$2") ? "{bcrypt}" + senha : "{noop}" + senha;
    }

    public Correntista getCorrentista() {
        return correntista;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + correntista.getPapel().name()));
    }

    @Override
    public String getPassword() {
        return encodedPassword;
    }

    @Override
    public String getUsername() {
        return correntista.getLogin();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !correntista.isBloqueado();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return !correntista.isBloqueado();
    }
}
