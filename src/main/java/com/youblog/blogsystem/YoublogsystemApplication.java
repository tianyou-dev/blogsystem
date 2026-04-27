package com.youblog.blogsystem;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

@SpringBootApplication
@MapperScan("com.youblog.blogsystem.mapper")// mapper接口有了Mapper注解也加上MapperScan注解,此为双保险
public class YoublogsystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(YoublogsystemApplication.class, args);
	}
}
