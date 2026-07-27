package com.example.van.core.domain;

import com.example.van.utilities.VanStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "VAN_TRANSACTION")
@Getter
@NoArgsConstructor
public class VanTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ordSeq")
    @SequenceGenerator(name = "ordSeq", sequenceName = "SEQ_VAN_TRAN", allocationSize = 1)
    @Column(name = "TRAN_ID")
    private Long tranId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "PRODUCT_NAME")
    private String productName;

    @Column(name = "AMOUNT")
    private Long amount;

    @Column(name = "STATUS")
    @Enumerated(EnumType.STRING)
    private VanStatus status;      // CREATED/PAID/...

    @Column(name = "APPROVAL_NO")
    private String approvalNo;  // 승인번호

    @Column(name = "PAYMENT_ID")
    private Long paymentId;

    @Column(name = "CORRELATION_ID")
    private String correlationId;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", insertable = false, updatable = false)
    private VanMember member;

    @Builder
    private VanTransaction(String userId, String productName, Long amount) {
        this.userId = userId;
        this.productName = productName;
        this.amount = amount;
        this.status = VanStatus.CREATED;
        this.createdAt = LocalDateTime.now();
    }

    public void changeStatus(VanStatus status) {
        this.status = status;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public void generatedApprovalNo() {
        String no = String.format("%018d", this.tranId);
        this.approvalNo = no;
    }

}
