package ar.utn.frsf.disenio.capital_humano.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;

/** Conexión al LDAP. Solo existe con el perfil "ldap"; sin ese perfil se usa el mock y no se abre ninguna conexión. */
@Configuration
@Profile("ldap")
public class LdapConfig {

    @Bean
    public LdapContextSource ldapContextSource(LdapProperties propiedades) {
        LdapContextSource origen = new LdapContextSource();
        origen.setUrl(propiedades.getUrl());
        origen.setBase(propiedades.getBase());
        origen.setUserDn(propiedades.getManagerDn());
        origen.setPassword(propiedades.getManagerPassword());
        return origen;
    }

    @Bean
    public LdapTemplate ldapTemplate(LdapContextSource origen) {
        return new LdapTemplate(origen);
    }
}