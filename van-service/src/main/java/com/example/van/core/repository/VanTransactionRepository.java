package com.example.van.core.repository;

import com.example.van.core.domain.VanTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VanTransactionRepository extends JpaRepository<VanTransaction, Long> {

    @Query("SELECT vt FROM VanTransaction vt JOIN FETCH vt.member WHERE vt.approvalNo = :approvalNo")
    Optional<VanTransaction> findByApprovalNo(@Param("approvalNo") String approvalNo);

    @Query(value = "SELECT vt FROM VanTransaction vt JOIN FETCH vt.member WHERE vt.userId = :userId",
            countQuery = "SELECT COUNT(vt) FROM VanTransaction vt JOIN vt.member WHERE vt.userId = :userId")
    Page<VanTransaction> findByUserId(String userId, Pageable pageable);

    @Query(value = "SELECT vt FROM VanTransaction vt JOIN FETCH vt.member WHERE vt.status = :status",
            countQuery = "SELECT COUNT(vt) FROM VanTransaction vt JOIN vt.member WHERE vt.status = :status")
    Page<VanTransaction> findByStatus(String status, Pageable pageable);
}
