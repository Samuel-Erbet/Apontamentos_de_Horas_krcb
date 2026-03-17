package com.example.apontamento.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity

public class WebSecurityConfig {


    // lógica responsável pelo login
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

        http
                // autoriza as seguintes rotas aos users
                .authorizeHttpRequests((requests) -> requests
                        .requestMatchers("/favicon.ico","/login","/css/**","/js/**").permitAll()
                        .anyRequest().authenticated()
                )
                // define a rota de pagina caso login funcione
                .formLogin((form) -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/menu", true)
                        .permitAll()
                )
                // permite somente uma sessão por conta
                .sessionManagement(session -> session
                        .invalidSessionUrl("/login?expired")
                        .maximumSessions(1)
                        .expiredUrl("/login?expired")
                )
                .logout(LogoutConfigurer::permitAll);

        return http.build();
    }


     @Bean
     PasswordEncoder passwordEncoder(){
         return new BCryptPasswordEncoder();
    }

}
