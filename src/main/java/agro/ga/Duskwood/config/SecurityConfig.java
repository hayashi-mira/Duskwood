package agro.ga.Duskwood.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** S1 : authentification par formulaire, mots de passe BCrypt, 3 rôles. */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/403", "/error", "/error/**").permitAll()
                .requestMatchers("/").authenticated()
                .requestMatchers("/mon-espace/**").hasRole("ADHERENT")
                .requestMatchers("/recoltes/**", "/stock/**", "/intrants/**").hasAnyRole("GESTIONNAIRE", "MAGASINIER")
                .anyRequest().hasRole("GESTIONNAIRE"))
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?deconnecte").permitAll())
            .exceptionHandling(e -> e.accessDeniedPage("/403"));
        return http.build();
    }
}
