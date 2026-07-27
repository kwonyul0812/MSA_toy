package com.example.payment.config;


import com.konasl.commonlib.springweb.correlation.EnableCorrelationFilter;
import com.konasl.commonlib.springweb.resttemplate.config.annotations.EnableRestTemplate;
import com.konasl.commonlib.logging.filter.LogginFilterConfig;
import com.konasl.commonlib.springweb.correlation.CorrelationFilterConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

// [config] 회사 공통 라이브러리 활성화 (개념: 켜면 자동으로 동작)
//  - LogginFilterConfig / CorrelationFilterConfig + @EnableCorrelationFilter
//      → 모든 요청에 추적ID(correlationId)를 자동 부여하고, 모든 로그에 T[correlationId]를 자동으로 찍어준다.
//        (신입은 MDC/필터를 직접 구현하지 않는다. 그냥 log.info(...)만 찍으면 된다.)
//  - @EnableRestTemplate → 커넥션 풀/타임아웃이 설정된 RestTemplate 빈을 자동 등록해준다. 주입만 받아 쓰면 된다.
@Configuration
@Import({
        LogginFilterConfig.class, CorrelationFilterConfig.class
})
@EnableRestTemplate
@EnableCorrelationFilter
public class ApplicationConfig {
}
