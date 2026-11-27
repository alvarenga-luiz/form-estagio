package br.edu.fatec.form_estagio.interceptor;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
public class ApiKeyInterceptor implements HandlerInterceptor {

	private static final String CABECALHO = "X-API-KEY";

	private final Set<String> chavesValidas;

	public ApiKeyInterceptor(@Value("${app.api.keys}") Set<String> chavesValidas) {
		this.chavesValidas = chavesValidas;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
			Object handler) throws Exception {

		
		if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			return true;
		}

		String apiKey = request.getHeader(CABECALHO);

		if (apiKey == null || !chavesValidas.contains(apiKey)) {
			log.warn("Acesso negado à rota {} {} (chave ausente ou inválida)",
					request.getMethod(), request.getRequestURI());
			response.setStatus(HttpStatus.UNAUTHORIZED.value());
			response.setContentType("application/json;charset=UTF-8");
			response.getWriter().write(
					"{\"status\":401,\"erro\":\"Unauthorized\","
					+ "\"mensagem\":\"Chave de API ausente ou inválida. Envie o cabeçalho X-API-KEY.\"}");
			return false; 
		}
		return true;
	}
}
