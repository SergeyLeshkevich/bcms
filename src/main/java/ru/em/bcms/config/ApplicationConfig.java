package ru.em.bcms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import ru.em.bcms.security.JwtTokenFilter;
import ru.em.bcms.security.JwtTokenProvider;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor(onConstructor = @__(@Lazy))
public class ApplicationConfig {

    private final JwtTokenProvider tokenProvider;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @SneakyThrows
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement()
                        .addList("bearerAuth"))
                .components(
                        new Components()
                                .addSecuritySchemes("bearerAuth",
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                )
                .info(new Info()
                        .title("Bank Card Management System")
                        .description("Spring Boot application for Effective Mobile")
                        .version("1.0")
                );
    }

    @Bean
    @SneakyThrows
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(configurer ->
                        configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling.authenticationEntryPoint(((request, response, authException) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.getWriter().write("Unauthorized.");
                        }))
                )
                .authorizeHttpRequests(configurer -> {
                    configurer.requestMatchers("/auth/**", "/swagger-ui/**", "/v3/api-docs/**", "/docs/openapi.yaml").permitAll();

                    configurer.requestMatchers("/api/users/**").hasRole("ADMIN");
                    configurer.requestMatchers(HttpMethod.POST, "/api/bank-cards").hasRole("ADMIN");
                    configurer.requestMatchers(HttpMethod.PATCH, "/api/bank-cards/{id}/block").hasRole("ADMIN");
                    configurer.requestMatchers(HttpMethod.PATCH, "/api/bank-cards/{id}/activate").hasRole("ADMIN");
                    configurer.requestMatchers(HttpMethod.DELETE, "/api/bank-cards/{id}").hasRole("ADMIN");
                    configurer.requestMatchers(HttpMethod.GET, "/api/bank-cards").hasRole("ADMIN");

                    configurer.requestMatchers(HttpMethod.POST, "/api/bank-cards/filter").hasRole("USER");
                    configurer.requestMatchers(HttpMethod.POST, "/api/bank-cards/request-block").hasRole("USER");
                    configurer.requestMatchers(HttpMethod.POST, "/api/bank-cards/transfer").hasRole("USER");
                    configurer.requestMatchers(HttpMethod.GET, "/api/bank-cards/{id}/balance").hasRole("USER");
                    configurer.requestMatchers(HttpMethod.GET, "/api/bank-cards/{id}").hasRole("USER");

                    configurer.anyRequest().authenticated();

                })
                .anonymous(AbstractHttpConfigurer::disable)
                .addFilterBefore(new JwtTokenFilter(tokenProvider),
                        UsernamePasswordAuthenticationFilter.class);
        return httpSecurity.build();
    }
}
