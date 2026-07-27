package com.example.payment.core.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "PAY_CARD")
@Getter
@NoArgsConstructor
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cardSeq")
    @SequenceGenerator(name = "cardSeq", sequenceName = "SEQ_PAY_CARD", allocationSize = 1)
    @Column(name = "CARD_ID")
    private Long cardId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "CARD_NO")
    private String cardNo;

    @Column(name = "BALANCE")
    private Long balance;

    @Column(name = "STATUS")
    private String status;

    public void setBalance(Long balance) {
        this.balance = balance;
    }
}
