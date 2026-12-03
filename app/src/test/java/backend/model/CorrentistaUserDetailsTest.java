package backend.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorrentistaUserDetailsTest {

    @Test
    void deveMapearPapelDeAdministradorParaRole() {
        Correntista correntista = new Correntista();
        correntista.setPapel(Papel.ADMINISTRADOR);
        correntista.setSenha("{bcrypt}hash");

        CorrentistaUserDetails userDetails = new CorrentistaUserDetails(correntista);

        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ADMINISTRADOR");
    }

    @Test
    void deveMapearPapelDeCorrentistaParaRole() {
        Correntista correntista = new Correntista();
        correntista.setPapel(Papel.CORRENTISTA);
        correntista.setSenha("{bcrypt}hash");

        CorrentistaUserDetails userDetails = new CorrentistaUserDetails(correntista);

        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_CORRENTISTA");
    }

    @Test
    void correntistaBloqueadoFicaDesabilitadoEComContaBloqueada() {
        Correntista correntista = new Correntista();
        correntista.setPapel(Papel.CORRENTISTA);
        correntista.setSenha("{bcrypt}hash");
        correntista.setBloqueado(true);

        CorrentistaUserDetails userDetails = new CorrentistaUserDetails(correntista);

        assertThat(userDetails.isEnabled()).isFalse();
        assertThat(userDetails.isAccountNonLocked()).isFalse();
    }
}
