package com.mediaHub.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.mediaHub.backend.security.JwtService;

@Configuration
//ye securities ko handle krne ke liye hai like password kaise hash hoga , kaun sa endpoint kaise use hoga like kiske liye authorization ki need hogi aur kiske liye nhi ye sb chiz.
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtService jwtService
    ) throws Exception {

        http
                .cors(Customizer.withDefaults()) //Iska kaam hai Spring Security ke andar CORS support enable karna. CorsConfig rules banata hai aur http.cors() Spring Security mein un rules ko activate karta hai.

                .csrf(AbstractHttpConfigurer::disable) //CSRF (Cross-Site Request Forgery) ek attack hai jisme attacker kisi logged-in user ke browser se unwanted request karwa sakta hai.

                .httpBasic(AbstractHttpConfigurer::disable)//Spring Security ka default HTTP Basic authentication disable karta hai.

                .formLogin(AbstractHttpConfigurer::disable) //Spring Security ka default login form disable karta hai. Tum apna React login page use kar rahe ho.

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS) //STATELESS ka matlab Spring Security server-side HTTP session maintain nahi karega. Har request mein client ko apna JWT token bhejna hoga.
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/users/login", "/api/users/register", "/api/users/logout").permitAll()
                        .anyRequest().authenticated() //Baaki sabhi endpoints par authentication required.
                )
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
