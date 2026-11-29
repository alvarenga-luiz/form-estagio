package br.edu.fatec.form_estagio.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Component
public class ApiKeyInterceptor implements HandlerInterceptor {

    private static final String HEADER_NAME = "X-API-KEY";

    // chaves lidas do application.properties (app.api.keys), separadas por vírgula
    @Value("${app.api.keys}")
    private List<String> chavesValidas;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        System.out.println("Passando rota API: " + path);

        String apiKey = request.getHeader(HEADER_NAME);

        if (apiKey == null || apiKey.isBlank() || !isValidApiKey(apiKey)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"erro\":\"X-API-KEY inválida ou ausente.\"}");
            return false;
        }

        return true;
    }

    private boolean isValidApiKey(String apiKey) {
        byte[] recebida = apiKey.trim().getBytes(StandardCharsets.UTF_8);
        return chavesValidas.stream()
                .map(String::trim)
                .anyMatch(chave -> MessageDigest.isEqual(recebida, chave.getBytes(StandardCharsets.UTF_8)));
    }
}
