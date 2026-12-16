package clinic.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

public class SessionRoleAuthenticationFilter extends OncePerRequestFilter {
    private final clinic.ClinicAuthService authService;

    public SessionRoleAuthenticationFilter(clinic.ClinicAuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object roleValue = session.getAttribute("role");
            Object usernameValue = session.getAttribute("username");
            String username = usernameValue instanceof String value ? value : null;
            boolean active = roleValue instanceof String role && switch (role) {
                case "ADMIN" -> authService.isAdminAccount(username);
                case "STAFF" -> authService.isStaffAccountActive(username);
                case "DOCTOR" -> authService.isDoctorAccountActive(username);
                case "PATIENT" -> true;
                default -> false;
            };
            if (active) {
                String role = (String) roleValue;
                var authentication = new UsernamePasswordAuthenticationToken(
                        username != null ? username : "session-user",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
            } else if (session != null && roleValue != null) {
                session.invalidate();
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
