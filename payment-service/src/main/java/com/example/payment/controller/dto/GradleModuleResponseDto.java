package com.example.payment.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GradleModuleResponseDto {
    @NotNull
    @JsonProperty("id")
    @ApiModelProperty(value = "고유아이디", position = 1, example = "1")
    private String id;

    @NotNull
    @JsonProperty("name")
    @ApiModelProperty(value = "라이브러리 이름", position = 2, example = "swagger")
    private String name;

    @NotBlank
    @JsonProperty("description")
    @ApiModelProperty(value = "라이브러리 설명", position = 3, example = "API Document")
    private String description;

    @NotBlank
    @JsonProperty("script")
    @ApiModelProperty(value = "스크립트", position = 4, example = "compile(\"com.konasl.commonlibs:swagger-ui:4.0.1-nexuspay\")")
    private String script;

    @NotBlank
    @JsonProperty("groupName")
    @ApiModelProperty(value = "그룹 이름", position = 5, example = "dependencies (default = NONE)")
    private String groupName = "NONE";

    @NotBlank
    @JsonProperty("groupOwner")
    @ApiModelProperty(value = "그룹 소유자", position = 6, example = "buildscript (default = NONE)")
    private String groupOwner = "NONE";

    @JsonProperty("relationConfig")
    @ApiModelProperty(value = "라이브러리 default config 파일", position = 7, example = "ApplicationHealthIndicator (default = NONE)")
    private String relationConfig = "NONE";

}
