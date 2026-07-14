/**
 * 文件功能：Spring Boot 后端启动入口。
 * 文件联系：启动时扫描 controller、service、entity、config 等包，
 * 注册 ProjectController、ProjectService 和 CorsConfig 等 Spring Bean。
 */
package com.flowsync.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
