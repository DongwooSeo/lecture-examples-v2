package com.growmighty.lectures.firstday.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync   // ProductIndexer의 @Async 활성화 — 색인(LLM 호출)을 요청 스레드 밖에서 실행
@SpringBootApplication(scanBasePackages = {
    "com.growmighty.lectures.firstday.product",
    "com.growmighty.lectures.firstday.common"   // 이게 없으면 GlobalExceptionHandler가 빈으로 안 뜬다
})
public class ProductServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
