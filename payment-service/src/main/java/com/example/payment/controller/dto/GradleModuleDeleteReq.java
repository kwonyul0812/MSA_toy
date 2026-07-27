package com.example.payment.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GradleModuleDeleteReq {

    @NotBlank
    @JsonProperty("id")
    @ApiModelProperty(value = "시퀀스", position = 1)
    private String id;

}
