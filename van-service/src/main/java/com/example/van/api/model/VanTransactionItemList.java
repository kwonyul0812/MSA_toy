package com.example.van.api.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@ApiModel(description = "주문조회 및 페이징")
public class VanTransactionItemList {

    @ApiModelProperty(value="주문목록", position = 1)
    private List<VanTransactionItem> content;

    @ApiModelProperty(value="현재 페이지 번호", position = 2)
    private int pageNumber;         // 현재 페이지 번호

    @ApiModelProperty(value="전체 페이지 번호", position = 3)
    private int totalPageNumber;    // 전체 페이지 번호

    @ApiModelProperty(value="전체 개수", position = 4)
    private long totalCount;        // 전체 개수
}
