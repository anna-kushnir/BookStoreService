package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception.authenticationEntryPoint(
                        new LoginUrlAuthenticationEntryPoint("/login")))

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .deleteCookies("jwt")
                        .clearAuthentication(true)
                        .permitAll()
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/favicon.ico").permitAll()

                        .requestMatchers("/employees", "/employees/add", "/employees/*/delete").hasRole("ADMIN")
                        .requestMatchers("/employees/*", "/employees/*/edit").hasAnyRole("EMPLOYEE", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/orders/confirm").hasAnyRole("EMPLOYEE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/orders/checkout").hasRole("CUSTOMER")
                        .requestMatchers("/orders/employee/**", "/orders/unconfirmed").hasAnyRole("EMPLOYEE", "ADMIN")
                        .requestMatchers("/orders/client/**").hasRole("CUSTOMER")

                        .requestMatchers("/books/add", "/books/*/edit", "/books/*/delete").hasAnyRole("EMPLOYEE", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/books", "/books/**").hasAnyRole("CUSTOMER", "EMPLOYEE", "ADMIN")

                        .requestMatchers("/clients").hasAnyRole("EMPLOYEE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/clients/*/block", "/clients/*/unblock").hasAnyRole("EMPLOYEE", "ADMIN")

                        .requestMatchers("/clients/*/basket", "/clients/*/basket/**").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.POST, "/clients/*/delete").hasRole("CUSTOMER")

                        .requestMatchers("/clients/*", "/clients/*/edit").hasAnyRole("CUSTOMER", "EMPLOYEE", "ADMIN")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
