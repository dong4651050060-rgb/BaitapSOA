package com.example.bthsoa.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.bthsoa.security.AuthInterceptor;

/** Đăng ký AuthInterceptor để bảo vệ toàn bộ API /products. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	private final AuthInterceptor authInterceptor;

	public WebConfig(AuthInterceptor authInterceptor) {
		this.authInterceptor = authInterceptor;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(authInterceptor)
        .addPathPatterns("/orders", "/orders/**", "/order_items", "/order_items/**");
	}
	
}
