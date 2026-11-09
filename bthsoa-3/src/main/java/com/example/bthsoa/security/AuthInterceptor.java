package com.example.bthsoa.security;

import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Xác thực request bằng SERVICE ĐĂNG NHẬP ở bài thực hành số 2.
 *
 * Product service KHÔNG tự giải mã JWT và KHÔNG giữ JWT_SECRET. Thay vào đó nó chuyển
 * tiếp header Authorization sang  POST {auth.service.url}/auth  của service bài 2:
 *   - 200       -> token hợp lệ, cho request đi tiếp vào controller
 *   - 401       -> token sai / hết hạn, trả 401 cho client
 *   - lỗi khác  -> service bài 2 không dùng được, trả 503
 *
 * Cách làm này đúng tinh thần SOA: mỗi service một việc, việc xác thực chỉ nằm ở một nơi.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

	private final RestClient authClient;

	public AuthInterceptor(@Value("${auth.service.url}") String authServiceUrl) {
		// Ép dùng HTTP/1.1 (service Express của bài 2 không cần HTTP/2) và đặt timeout
		// để product service không bị treo nếu service xác thực chậm hoặc không phản hồi.
		HttpClient httpClient = HttpClient.newBuilder()
				.version(HttpClient.Version.HTTP_1_1)
				.connectTimeout(Duration.ofSeconds(3))
				.build();
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
		requestFactory.setReadTimeout(Duration.ofSeconds(5));

		this.authClient = RestClient.builder()
				.baseUrl(authServiceUrl)
				.requestFactory(requestFactory)
				.build();
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws IOException {

		// Request preflight của trình duyệt (CORS) không mang token, cho qua.
		if (HttpMethod.OPTIONS.matches(request.getMethod())) {
			return true;
		}

		String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authHeader == null || authHeader.isBlank()) {
			writeError(response, HttpStatus.UNAUTHORIZED, "Bạn chưa cung cấp token");
			return false;
		}

		try {
			authClient.post()
					.uri("/auth")
					.header(HttpHeaders.AUTHORIZATION, authHeader)
					.retrieve()
					.toBodilessEntity(); // 2xx -> không ném exception
			return true;
		} catch (HttpClientErrorException ex) { // service bài 2 trả 4xx (thực tế là 401)
			writeError(response, HttpStatus.UNAUTHORIZED, "Token không hợp lệ hoặc đã hết hạn");
			return false;
		} catch (RestClientException ex) { // service bài 2 tắt, timeout hoặc trả 5xx
			writeError(response, HttpStatus.SERVICE_UNAVAILABLE, "Không kết nối được tới dịch vụ xác thực");
			return false;
		}
	}

	private void writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write("{\"message\":\"" + message + "\"}");
	}
}
