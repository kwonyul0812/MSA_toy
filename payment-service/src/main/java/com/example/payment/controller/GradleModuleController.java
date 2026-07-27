package com.example.payment.controller;

import com.example.payment.controller.dto.GradleModuleDeleteReq;
import com.example.payment.controller.dto.GradleModuleRequestDto;
import com.example.payment.controller.dto.GradleModuleResponseDto;
import com.example.payment.controller.dto.GradleModuleResponseIdDto;
import com.example.payment.controller.dto.GradleModuleUpdateReq;
import com.example.payment.entity.GradleModuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/GradleModule")
@Api("empty 프로젝트 API")
@RequiredArgsConstructor
public class GradleModuleController {
    private final GradleModuleService gradleModuleService;
    private final String UTF8 = "application/json;charset=UTF-8";


    @RequestMapping(method = RequestMethod.GET, produces = {UTF8}, value = "/gradle-module/{id}")
    @ApiOperation(value = "단일 모듈 정보 조회", notes = "단일 모듈 정보 조회", response = GradleModuleResponseDto.class)
    public @ResponseBody
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "성공"),
        @ApiResponse(code = 400, message = "실패")
    })
    ResponseEntity<?> getModule(@RequestParam String id) {
        return ResponseEntity.ok(gradleModuleService.getSingleModuleById(id));
    }

    @RequestMapping(method = RequestMethod.POST, produces = {UTF8}, value = "/gradle-module")
    @ApiOperation(value = "모듈 정보 저장", notes = "모듈 정보 저장(name, description, script, group_name, group_owner, relation_config)")
    public @ResponseBody
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "성공"),
        @ApiResponse(code = 400, message = "실패")
    })
    ResponseEntity<?> saveModule(@RequestBody @Valid @ApiParam(value = "저장할 모듈", required = true) GradleModuleRequestDto request) {
        return ResponseEntity.ok(new GradleModuleResponseIdDto(gradleModuleService.saveGradleModule(request.to())));
    }

    @RequestMapping(method = RequestMethod.PUT, produces = {UTF8})
    @ApiOperation(value = "모듈 정보 수정", notes = "모듈 정보 수정(id ,name, description, script, group_name, group_owner, relation_config)", response = ResponseEntity.class)
    public @ResponseBody
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "성공"),
        @ApiResponse(code = 400, message = "실패")
    })
    ResponseEntity<?> updateModule(@RequestBody @Valid @ApiParam(value = "수정할 모듈", required = true) GradleModuleUpdateReq req) {
        return ResponseEntity.ok(new GradleModuleResponseIdDto(gradleModuleService.updateGradleModule(req)));
    }

    @RequestMapping(method = RequestMethod.DELETE, produces = {UTF8})
    @ApiOperation(value = "모듈 정보 삭제", notes = "모듈 정보 삭제(id)", response = ResponseEntity.class)
    public @ResponseBody
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "성공"),
        @ApiResponse(code = 400, message = "실패")
    })
    ResponseEntity<?> deleteModule(@RequestBody @Valid @ApiParam(value = "삭제할 모듈", required = true) GradleModuleDeleteReq req) {
        gradleModuleService.removeGradleModule(req.getId());
        return ResponseEntity.ok().build();
    }
}
