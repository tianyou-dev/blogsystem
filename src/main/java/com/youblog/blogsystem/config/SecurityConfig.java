package com.youblog.blogsystem.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	// spring security必须要拿到数据库加密之后的密码才可以
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
		http
				.csrf(csrf -> csrf.disable())

				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/", "/list", "/css/**", "/js/**", "/img/**").permitAll()
						.requestMatchers("/api/login", "/login", "/api/register", "/register", "/error").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/articles/**", "/api/categories/**").permitAll()
						.anyRequest().authenticated()
				)
				// 开启spring security自带的form表单登录
				.formLogin(form -> form

						.loginPage("/login")
						.loginProcessingUrl("/api/login")
						.defaultSuccessUrl("/list", true)
						.permitAll()
				)
				.logout(logout -> logout
						.logoutUrl("/api/logout")
						.logoutSuccessUrl("/list")
						.permitAll()
				);
		return http.build();
	}


}
