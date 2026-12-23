
package com.algoiq.exam.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class Config {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {

        UserDetails admin = User.builder()
                              .username("admin")
                              .password(encoder.encode("admin123"))
                              .roles("ADMIN")
                              .build();

        UserDetails trader = User.builder()
                               .username("trader")
                               .password(encoder.encode("trader123"))
                               .roles("TRADER")
                               .build();

        UserDetails viewer = User.builder()
                               .username("viewer")
                               .password(encoder.encode("viewer123"))
                               .roles("VIEWER")
                               .build();

        return new InMemoryUserDetailsManager(
                admin, trader, viewer);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
    	
    	http
          .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
          .headers(h -> h.frameOptions(f -> f.sameOrigin()))
          .authorizeHttpRequests(auth -> auth.requestMatchers("/style.css", "/login.html", "/csrf").permitAll()
          .requestMatchers("/h2-console/**").hasRole("ADMIN")
          .requestMatchers(HttpMethod.POST, "/api/orders").hasAnyRole("TRADER", "ADMIN")
          .requestMatchers(HttpMethod.DELETE, "/api/orders/*").hasAnyRole("TRADER", "ADMIN")
          .requestMatchers(HttpMethod.POST, "/api/instruments").hasRole("ADMIN")
          .requestMatchers(HttpMethod.DELETE, "/api/instruments/**").hasRole("ADMIN")
          .anyRequest().authenticated())
          .formLogin(f -> f.loginPage("/login.html").loginProcessingUrl("/login")
              .defaultSuccessUrl("/", true).failureUrl("/login.html?error").permitAll())
          .logout(l -> l.logoutSuccessUrl("/login.html?logout").permitAll());
        return http.build();
    }
}
