
package ar.codigomariano.config;

import ar.codigomariano.security.JwtAuthenticationFilter;
import ar.codigomariano.security.AdministradorGeneralAuthenticationSuccessHandler;
import ar.codigomariano.security.PerfilActivoFilter;
import ar.codigomariano.service.UsuarioUserDetailsService;
import ar.codigomariano.service.AutenticacionUserDetailsService;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.context.annotation.Primary;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AdministradorGeneralAuthenticationSuccessHandler administradorGeneralSuccessHandler;
    private final PerfilActivoFilter perfilActivoFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            AdministradorGeneralAuthenticationSuccessHandler administradorGeneralSuccessHandler,
            PerfilActivoFilter perfilActivoFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.administradorGeneralSuccessHandler = administradorGeneralSuccessHandler;
        this.perfilActivoFilter = perfilActivoFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Autenticación de la API para los siete roles comunes.
    @Bean
    @Primary
    public AuthenticationManager authenticationManager(
            UsuarioUserDetailsService usuarioUserDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(usuarioUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    // Autenticación del formulario web.
    @Bean(name = "webAuthenticationManager")
    public AuthenticationManager webAuthenticationManager(
            AutenticacionUserDetailsService autenticacionUserDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(autenticacionUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/alumnos",
                    "/api/alumnos/**"
                ).hasRole("ALUMNO")
                .anyRequest().denyAll()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )
            )
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(
            HttpSecurity http,
            @Qualifier("webAuthenticationManager")
            AuthenticationManager webAuthenticationManager)
            throws Exception {

        http
            .authenticationManager(webAuthenticationManager)
            .authorizeHttpRequests(auth -> auth
            		.requestMatchers(
            			    "/login",
            			    "/acceso-denegado",
            			    "/css/**",
            			    "/js/**",
            			    "/images/**"
            			).permitAll()
                .requestMatchers(
                    "/seleccionar-perfil",
                    "/seleccionar-perfil/**"
                ).authenticated()
                .requestMatchers("/alumno/**").hasRole("ALUMNO")
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
            	    .accessDeniedPage("/acceso-denegado")
            	)
            
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("dni")
                .passwordParameter("contrasena")
                .successHandler(administradorGeneralSuccessHandler)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login")
                .permitAll()
            )
            .addFilterBefore(
                perfilActivoFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}



