package br.edu.fatec.form_estagio.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Component
public class ApiKeyInterceptor implements HandlerInterceptor {

    private final Set<String> CHAVES_VALIDAS = Set.of(
            "fatec123",
            "estagio123"
    );

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        System.out.println("Passando rota API: " + path);

        String apiKey = request.getHeader("X-API-KEY");

        if (apiKey == null || !isValidApiKey(apiKey)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write("X-API-KEY inválida ou ausente.");
            return false;
        }

        return true;
    }

    private boolean isValidApiKey(String apiKey) {
        return CHAVES_VALIDAS.contains(apiKey);
    }
}