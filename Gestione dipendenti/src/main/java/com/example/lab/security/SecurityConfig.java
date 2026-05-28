package com.example.lab.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {
    private final AuthenticationProvider aut;

    public SecurityConfig(AuthenticationProvider aut) {
        this.aut = aut;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/home",
                        "/css/**", "/js/**", "/register", "/registerV").permitAll()
                .requestMatchers("/gestione").hasRole("ADMIN")
                .requestMatchers("/gestioneProgetti").hasRole("ADMIN")
                .requestMatchers("/dipendentiProgetto").hasRole("ADMIN")
                .requestMatchers("/formP").hasRole("ADMIN")
                .requestMatchers("/gestioneProgetti").hasRole("ADMIN")
                .requestMatchers("/delete").hasRole("ADMIN")
                .requestMatchers("/insertProgetto").hasRole("ADMIN")
                .requestMatchers("/deleteP").hasRole("ADMIN")
                .requestMatchers("/modificaP").hasRole("ADMIN")
                .requestMatchers("/updateP").hasRole("ADMIN")
                .requestMatchers("/search").hasRole("ADMIN")
                .requestMatchers("/searchAge").hasRole("ADMIN")
                .requestMatchers("/user/**").hasRole("GUEST")
                .anyRequest().authenticated()).authenticationProvider(aut).formLogin(form -> form
                .loginPage("/login").permitAll().usernameParameter("email").passwordParameter("password")
                .successHandler(roleBasedSuccessHandler())  // redirect per ruolo
                .failureUrl("/login?error")).logout(logout -> logout
                        .logoutUrl("/logout")
                        .invalidateHttpSession(true)
                        .logoutSuccessUrl("/login?logout")
                //RICORDA LOGOUT CON POST!!
        ).exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));
        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return (request, response, authentication) -> {
            var auths = authentication.getAuthorities();
            boolean isAdmin = auths.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean isUser = auths.stream().anyMatch(a -> a.getAuthority().equals("ROLE_GUEST"));
            if (isAdmin) response.sendRedirect("/home");
            else if (isUser) response.sendRedirect("/user/dipview");
            else response.sendRedirect("/login");
        };
    }
}
