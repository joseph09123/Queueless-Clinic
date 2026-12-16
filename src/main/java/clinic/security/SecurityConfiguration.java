package clinic.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

@Configuration
public class SecurityConfiguration {
    @Bean
    public SessionRoleAuthenticationFilter sessionRoleAuthenticationFilter(clinic.ClinicAuthService authService) {
        return new SessionRoleAuthenticationFilter(authService);
    }

    @Bean
    public FilterRegistrationBean<SessionRoleAuthenticationFilter> disableContainerRegistration(
            SessionRoleAuthenticationFilter filter) {
        FilterRegistrationBean<SessionRoleAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain clinicSecurityFilterChain(HttpSecurity http,
                                                           SessionRoleAuthenticationFilter sessionRoleFilter) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/patient.html", "/staff.html", "/doctor.html", "/admin.html",
                        "/css/**", "/js/**", "/*.css", "/*.js", "/favicon.ico",
                        "/api/auth/**", "/api/clinic-settings", "/api/services", "/api/public/**", "/api/contact/**")
                    .permitAll()
                .requestMatchers(HttpMethod.GET, "/api/patient/slots").permitAll()
                .requestMatchers("/api/admin/**", "/api/staff/accounts").hasRole("ADMIN")
                .requestMatchers("/api/staff/**").hasAnyRole("STAFF", "ADMIN")
                .requestMatchers("/api/doctor/**").hasRole("DOCTOR")
                .requestMatchers("/api/patient/**").hasRole("PATIENT")
                .anyRequest().denyAll())
            .addFilterBefore(sessionRoleFilter, AnonymousAuthenticationFilter.class);
        return http.build();
    }
}
