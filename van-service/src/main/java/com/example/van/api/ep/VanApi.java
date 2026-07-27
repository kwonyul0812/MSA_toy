package com.example.van.api.ep;

import com.example.van.api.model.VanTransactionItem;
import com.example.van.api.model.VanTransactionItemList;
import com.example.van.api.model.VanTransactionRequest;
import com.example.van.api.model.VanTransactionResponse;
import com.example.van.core.service.VanService;
import com.example.van.utilities.BaseResponse;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/van")
@Api("거래수신 API")
public class VanApi {

    private final VanService vanService;

    @Autowired
    public VanApi(VanService vanService) {
        this.vanService = vanService;
    }

    @PostMapping("/order")
    @ApiOperation(value = "주문 생성", notes = "주문 생성(userId, productName, amount)", response = VanTransactionResponse.class)
    public BaseResponse<VanTransactionResponse> createAndPay(
            @RequestBody @Valid @ApiParam(value = "주문 요청정보", required = true) VanTransactionRequest request) {
        VanTransactionResponse response = vanService.createAndPay(request);
        return BaseResponse.ok(response);
    }

    @PostMapping("/order/cancel/{id}")
    @ApiOperation(value = "주문 취소", notes = "주문 취소(traId)", response = VanTransactionResponse.class)
    public BaseResponse<VanTransactionResponse> cancel(@PathVariable Long id) {
        VanTransactionResponse res = vanService.cancel(id);
        return BaseResponse.ok(res);
    }

    @GetMapping("/order/{id}")
    @ApiOperation(value = "주문 단건조회", notes = "주문 단건조회(tranId)", response = VanTransactionResponse.class)
    public BaseResponse<VanTransactionResponse> get(@PathVariable @ApiParam(value = "거래ID", required = true, example = "1") Long id) {
        VanTransactionResponse response = vanService.get(id);
        return BaseResponse.ok(response);
    }

    @GetMapping("/transactions/approval/{approvalNo}")
    @ApiOperation(value = "승인번호 단건조회",
            notes = "승인번호 단건 조회(approvalNo)",
            response = VanTransactionItem.class)
    public BaseResponse<VanTransactionItem> getByApproval(@PathVariable @ApiParam(value = "승인번호", required = true) String approvalNo) {
        VanTransactionItem vanTransactionItem = vanService.getByApprovalNo(approvalNo);
        return BaseResponse.ok(vanTransactionItem);
    }

    @GetMapping("/transactions")
    @ApiOperation(value = "주문 목록조회", notes = "주문 목록조회(userId, status, page, size)", response = VanTransactionItemList.class)
    public BaseResponse<VanTransactionItemList> getList(@RequestParam(required = false) @ApiParam(value = "회원ID") String userId,
                                                        @RequestParam(required = false) @ApiParam(value = "주문 상태값") String status,
                                                        @RequestParam(required = false, defaultValue = "0") @ApiParam(value = "페이지", example = "0") int page,
                                                        @RequestParam(required = false, defaultValue = "10") @ApiParam(value = "개수", example = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("tranId").descending());

        return (userId != null)
                ? BaseResponse.ok(vanService.searchByUser(userId, pageable))
                : BaseResponse.ok(vanService.search(status, pageable));
    }


}
