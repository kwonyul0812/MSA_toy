package com.example.payment.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.payment.entity.GradleModule;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
public class GradleModuleRequestDto {

    @NotNull
    @JsonProperty("name")
    @ApiModelProperty(value = "라이브러리 이름", position = 1, example = "swagger")
    private String name;

    @NotBlank
    @JsonProperty("description")
    @ApiModelProperty(value = "라이브러리 설명", position = 2, example = "API Document")
    private String description;

    @NotBlank
    @JsonProperty("script")
    @ApiModelProperty(value = "스크립트", position = 3, example = "compile(\"com.konasl.commonlibs:swagger-ui:4.0.1-nexuspay\")")
    private String script;

    @NotBlank
    @JsonProperty("groupName")
    @ApiModelProperty(value = "그룹 이름", position = 4, example = "dependencies (default = NONE)")
    private String groupName = "NONE";

    @NotBlank
    @JsonProperty("groupOwner")
    @ApiModelProperty(value = "그룹 소유자", position = 5, example = "buildscript (default = NONE)")
    private String groupOwner = "NONE";

    @JsonProperty("relationConfig")
    @ApiModelProperty(value = "라이브러리 default config 파일", position = 6, example = "ApplicationHealthIndicator (default = NONE)")
    private String relationConfig = "NONE";


    public GradleModule to(){
        GradleModule gm = new GradleModule();
        gm.setDescription(this.description);
        gm.setScript(this.script);
        gm.setGroupName(this.groupName);
        gm.setGroupOwner(this.groupOwner);
        gm.setRelationConfig(relationConfig);
        return gm;
    }
}
