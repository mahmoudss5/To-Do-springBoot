package com.luv2code.springboot.todos.Config;

import com.luv2code.springboot.todos.Service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenicationFilter extends OncePerRequestFilter {

    final private JwtService jwtService;
    final private UserDetailsService userDetailsService;

    public JwtAuthenicationFilter(JwtService jwtService, @Lazy UserDetailsService userDetailsServiceImp) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsServiceImp;
    }

    @Override
    protected boolean shouldNotFilter(@NotNull HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/swagger-resources") ||
                path.startsWith("/webjars") ||
                path.startsWith("/docs") ||
                path.equals("/swagger-ui.html") ||
                path.startsWith("/api/auth");
    }

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // check if he going to login or register and if that pass it to another filter
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            jwt = authHeader.substring(7);

            // Validate that JWT is not empty
            if (jwt == null || jwt.trim().isEmpty()) {
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            userEmail = jwtService.extractUsername(jwt);

            // check if user email is not null and the user did not singed in yet
            if (userEmail != null && !userEmail.trim().isEmpty()
                    && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    // set the authentication token
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                } else {
                    // Token is invalid - clear context
                    SecurityContextHolder.clearContext();
                }
            } else if (userEmail == null || userEmail.trim().isEmpty()) {
                // Username extraction failed - clear context
                SecurityContextHolder.clearContext();
            }
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // Token expired - clear context and let Spring Security handle it
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        } catch (io.jsonwebtoken.security.SignatureException | io.jsonwebtoken.MalformedJwtException
                | io.jsonwebtoken.UnsupportedJwtException | IllegalArgumentException e) {
            // Invalid token signature, malformed token, or unsupported token
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException e) {
            // User not found - clear context and let Spring Security handle it
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        } catch (Exception e) {
            // Other exceptions (e.g., parsing errors) - clear context and log
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        // pass him to the next fillter chain
        filterChain.doFilter(request, response);

    }
}
