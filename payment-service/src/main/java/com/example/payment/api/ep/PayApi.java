package com.example.payment.api.ep;

import com.example.payment.api.model.PaymentEvent;
import com.example.payment.api.model.PaymentRequest;
import com.example.payment.api.model.PaymentResponse;
import com.example.payment.core.service.PaymentService;
import com.example.payment.utilities.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@RestController()
@RequestMapping("/api/payments")
@Slf4j
public class PayApi {

    private final PaymentService paymentService;

    @Autowired
    public PayApi(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public BaseResponse<PaymentResponse> approve(@RequestBody PaymentRequest request) {
        log.info("[VAN-REQ] POST /api/payments tranId={}", request.getTranId());
        PaymentResponse response = paymentService.approve(request);
        log.info("[VAN-RES] {} {}", response.getStatus(), response.getResponseCode());
        return BaseResponse.ok(response);
    }

//    @PostMapping("/test")
//    public void test(@RequestBody PaymentRequest request) throws InterruptedException {
//        ExecutorService pool = Executors.newFixedThreadPool(10);
//        for (int i = 0; i < 10; i++) {
//            pool.submit(() -> paymentService.approve(request.getTranId(), request.getCardId(),
//                    request.getAmount(), request.getCorrelationId()));
//        }
//        pool.shutdown();
//        pool.awaitTermination(10, TimeUnit.SECONDS);
//    }

    @PostMapping("/cancel")
    public BaseResponse<PaymentResponse> cancel(@RequestParam Long paymentId) {
        log.info("[VAN-REQ] POST /api/payments/cancel paymentId={}", paymentId);
        PaymentResponse res = paymentService.cancel(paymentId);
        log.info("[VAN-RES] {} {}", res.getStatus(), res.getResponseCode());

        PaymentEvent event = new PaymentEvent();

        return BaseResponse.ok(res);
    }


}
