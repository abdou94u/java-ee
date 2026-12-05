package com.commercial.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

/**
 * Force l'encodage UTF-8 des requetes et des reponses.
 */
@WebFilter(urlPatterns = "/*")
public class EncodingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest demande, ServletResponse reponse, FilterChain chain)
            throws IOException, ServletException {
        demande.setCharacterEncoding(StandardCharsets.UTF_8.name());
        reponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        chain.doFilter(demande, reponse);
    }
}
