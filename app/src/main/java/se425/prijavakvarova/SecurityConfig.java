package se425.prijavakvarova;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(access -> access
                .requestMatchers("/", "/login", "/css/**", "/error").permitAll()
                .requestMatchers("/upravnik", "/upravnik/**").hasRole("MANAGER")
                .requestMatchers("/prijave/nova", "/prijave/moje").hasRole("RESIDENT")
                .requestMatchers(HttpMethod.POST, "/prijave").hasRole("RESIDENT")
                .anyRequest().authenticated());
        http.formLogin(login -> login
                .loginPage("/login")
                .usernameParameter("email")
                .defaultSuccessUrl("/nalog", true)
                .permitAll());
        http.logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JdbcUserDetailsManager userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager users = new JdbcUserDetailsManager(dataSource);
        users.setUsersByUsernameQuery("SELECT email, password, enabled FROM users WHERE email = ?");
        users.setAuthoritiesByUsernameQuery("SELECT email, role FROM users WHERE email = ?");
        return users;
    }
}
