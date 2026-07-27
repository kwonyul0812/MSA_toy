package com.example.clr.config;


import com.konasl.commonlib.logging.filter.LogginFilterConfig;
import com.konasl.commonlib.springweb.correlation.CorrelationFilterConfig;
import com.konasl.commonlib.springweb.correlation.EnableCorrelationFilter;
import com.konasl.commonlib.springweb.resttemplate.config.annotations.EnableRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2
public class SwaggerConfig {
    @Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
            .groupName("EMP")
            .apiInfo(apiInfo())
            .select()
            .apis(RequestHandlerSelectors.any())
            .paths(PathSelectors.any())
            .build()
            ;
    }

    private ApiInfo apiInfo(){
        return new ApiInfoBuilder()
            .title("Empty Project Swagger")
            .description("Description : Generate Empty Project with kona librarys")
            .version("1.0.0")
            .license("License : KONAI")
            .build();
    }
}
