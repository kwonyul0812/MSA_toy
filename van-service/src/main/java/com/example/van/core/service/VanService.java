package com.example.van.core.service;

import com.example.van.api.model.*;
import com.example.van.core.domain.VanTransaction;
import com.example.van.core.repository.VanTransactionRepository;
import com.example.van.utilities.BaseResponse;
import com.example.van.utilities.BizException;
import com.example.van.utilities.ErrorCode;
import com.example.van.utilities.VanStatus;
import com.konasl.commonlib.springweb.correlation.core.ContextField;
import com.konasl.commonlib.springweb.correlation.core.RequestContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class VanService {

    private final VanTransactionRepository vanTransactionRepository;
    private final RestTemplate restTemplate;
//    private final ClientProperties clients;

    @Value("${clients.payment-url}/api/payments")
    private String paymentUrl;

    @Autowired
    public VanService(VanTransactionRepository vanTransactionRepository, RestTemplate restTemplate) {
        this.vanTransactionRepository = vanTransactionRepository;
        this.restTemplate = restTemplate;
    }

    @Transactional(rollbackFor = Exception.class)
    public VanTransactionResponse createAndPay(VanTransactionRequest request) {
        VanTransaction vanTransaction = request.toEntity();
        vanTransaction.setCorrelationId(RequestContext.get(ContextField.CORRELATION_ID));

        vanTransactionRepository.save(vanTransaction);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        PaymentApproveRequest payReq = new PaymentApproveRequest(vanTransaction.getTranId(),
                61L, vanTransaction.getAmount());

        HttpEntity<PaymentApproveRequest> httpEntity = new HttpEntity<>(payReq, headers);

        try { // .class 파일 타입 사용시 제네릭 타입이 소거되는 문제 발생, JSON 역직렬화시 data는 객체가 아닌 LinkedHashMap(String, Object)으로 변환
            log.info("[SVR-REQ] POST http://localhost:8082/api/payments");
            ResponseEntity<BaseResponse<PaymentApproveResponse>> res = restTemplate.exchange(paymentUrl,
                    HttpMethod.POST, httpEntity, new ParameterizedTypeReference<BaseResponse<PaymentApproveResponse>>() {
                    });

            if (res.getBody() == null || res.getBody().getData() == null) {
                log.warn("[SVR-RES] empty payment response");
                vanTransaction.changeStatus(VanStatus.PAY_FAILED);
                vanTransactionRepository.save(vanTransaction);
                return VanTransactionResponse.from(vanTransaction);
            }

            BaseResponse<PaymentApproveResponse> body = res.getBody();
            log.info("[SVR-RES] {} {}", body.getData().getStatus(), body.getData().getResponseCode());
            vanTransaction.setPaymentId(body.getData().getPaymentId());

            if ("APPROVED".equals(body.getData().getStatus())) {
                vanTransaction.changeStatus(VanStatus.PAID);
                vanTransaction.generatedApprovalNo();
                vanTransactionRepository.save(vanTransaction);
            } else {
                vanTransaction.changeStatus(VanStatus.PAY_FAILED);
                vanTransactionRepository.save(vanTransaction);
            }
        } catch (RestClientException e) {
            vanTransaction.changeStatus(VanStatus.PAY_FAILED);
            vanTransactionRepository.save(vanTransaction);
            log.error("[ERROR] payment call failed", e);
        }

        return VanTransactionResponse.from(vanTransaction);
    }

    @Transactional(rollbackFor = Exception.class)
    public VanTransactionResponse cancel(Long id) {
        VanTransaction vanTransaction = vanTransactionRepository.findById(id)
                .orElseThrow(() -> new BizException(ErrorCode.TRAN_NOT_FOUND));

        if (!(vanTransaction.getStatus() == VanStatus.PAID)) {
            throw new BizException(ErrorCode.INVALID_REQUEST);
        }

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            log.info("[SVR-REQ] POST /api/payments/cancel?paymentId={}", vanTransaction.getPaymentId());
            ResponseEntity<BaseResponse<PaymentApproveResponse>> res =
                    restTemplate.exchange(paymentUrl + "/cancel?paymentId={paymentId}", HttpMethod.POST, httpEntity,
                            new ParameterizedTypeReference<BaseResponse<PaymentApproveResponse>>() {
                            }, vanTransaction.getPaymentId());

            if (res.getBody() == null || res.getBody().getData() == null) {
                log.warn("[SVR-RES] payment cancel request failed");
                return VanTransactionResponse.from(vanTransaction);
            }

            BaseResponse<PaymentApproveResponse> body = res.getBody();
            log.info("[SVR-RES] {} {}", body.getData().getStatus(), body.getData().getResponseCode());

            if ("CANCELED".equals(body.getData().getStatus())) {
                vanTransaction.changeStatus(VanStatus.CANCELED);
                vanTransactionRepository.save(vanTransaction);
            }
        } catch (RestClientException e) {
            log.error("[ERROR] payment call failed", e);
        }
        return VanTransactionResponse.from(vanTransaction);

    }

    @Transactional(readOnly = true)
    public VanTransactionResponse get(Long id) {
        VanTransaction result = vanTransactionRepository.findById(id)
                .orElseThrow(() -> new BizException(ErrorCode.TRAN_NOT_FOUND));

        return VanTransactionResponse.from(result);
    }

    @Transactional(readOnly = true)
    public VanTransactionItem getByApprovalNo(String approvalNo) {
        VanTransaction result = vanTransactionRepository.findByApprovalNo(approvalNo)
                .orElseThrow(() -> new BizException(ErrorCode.TRAN_NOT_FOUND));

        return VanTransactionItem.from(result);
    }

    @Transactional(readOnly = true)
    public VanTransactionItemList searchByUser(String userId, Pageable pageable) {

        Page<VanTransaction> result = vanTransactionRepository.findByUserId(userId, pageable);
        return wrap(result);
    }

    @Transactional(readOnly = true)
    public VanTransactionItemList search(String status, Pageable pageable) {
        Page<VanTransaction> result = (status != null)
                ? vanTransactionRepository.findByStatus(status, pageable)
                : vanTransactionRepository.findAll(pageable);
        return wrap(result);
    }

    private VanTransactionItemList wrap(Page<VanTransaction> page) {
        List<VanTransactionItem> content = new ArrayList<>();
        for (VanTransaction vt : page.getContent()) {
            content.add(VanTransactionItem.from(vt));
        }
        return new VanTransactionItemList(content, page.getNumber(), page.getTotalPages(), page.getTotalElements());
    }


}
