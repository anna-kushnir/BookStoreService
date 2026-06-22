package com.epam.rd.autocode.spring.project.conf;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig{

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/css/**", "/js/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/books", "/books/**").hasAnyRole("CUSTOMER", "EMPLOYEE")
                        .requestMatchers("/clients/{email}", "/employees/{email}").hasAnyRole("CUSTOMER", "EMPLOYEE")
                        .requestMatchers("/employees/**", "/orders/employee/**", "/orders/unconfirmed", "/books/add").hasRole("EMPLOYEE")
                        .requestMatchers("/clients/{email}/basket/**", "/clients/{email}/delete").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.POST, "/orders/confirm").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.POST, "/orders/checkout").hasRole("CUSTOMER")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/books", true)
                        .permitAll()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }
}
