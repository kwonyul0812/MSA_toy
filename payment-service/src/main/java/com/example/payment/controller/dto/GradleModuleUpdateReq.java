package com.example.payment.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GradleModuleUpdateReq {

    @NotBlank
    @JsonProperty("id")
    @ApiModelProperty(value = "시퀀스", position = 1)
    private String id;

    @JsonProperty("name")
    @ApiModelProperty(value = "라이브러리 이름", position = 2)
    private String name;

    @JsonProperty("description")
    @ApiModelProperty(value = "라이브러리 설명", position = 3)
    private String description;

    @JsonProperty("script")
    @ApiModelProperty(value = "스크립트", position = 4)
    private String script;

    @JsonProperty("groupName")
    @ApiModelProperty(value = "그룹 이름", position = 5)
    private String groupName;

    @JsonProperty("groupOwner")
    @ApiModelProperty(value = "그룹 소유자", position = 6)
    private String groupOwner;

    @JsonProperty("relationConfig")
    @ApiModelProperty(value = "라이브러리 default config 파일", position = 7)
    private String relationConfig;
}
