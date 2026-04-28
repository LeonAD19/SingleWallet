package com.GroupSix.SingleWallet.repository;

import com.GroupSix.SingleWallet.model.RecurringTransfer;
import com.GroupSix.SingleWallet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecurringTransferRepository extends JpaRepository<RecurringTransfer, Long> {
    List<RecurringTransfer> findByUserOrderByCreatedAtDesc(User user);
}
