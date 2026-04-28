package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.RecurringTransferRequestDto;
import com.GroupSix.SingleWallet.dto.RecurringTransferResponseDto;
import com.GroupSix.SingleWallet.model.Bank_Accounts;
import com.GroupSix.SingleWallet.model.RecurringTransfer;
import com.GroupSix.SingleWallet.model.User;
import com.GroupSix.SingleWallet.repository.BankAccountsRepository;
import com.GroupSix.SingleWallet.repository.RecurringTransferRepository;
import com.GroupSix.SingleWallet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class RecurringTransferService {

    private static final Set<String> ALLOWED_FREQUENCIES = Set.of("weekly", "biweekly", "monthly");

    private final RecurringTransferRepository recurringTransferRepository;
    private final UserRepository userRepository;
    private final BankAccountsRepository bankAccountsRepository;

    public RecurringTransferService(RecurringTransferRepository recurringTransferRepository,
                                    UserRepository userRepository,
                                    BankAccountsRepository bankAccountsRepository) {
        this.recurringTransferRepository = recurringTransferRepository;
        this.userRepository = userRepository;
        this.bankAccountsRepository = bankAccountsRepository;
    }

    @Transactional
    public RecurringTransferResponseDto createRecurringTransfer(String email, RecurringTransferRequestDto request) {
        if (request.getFromPlaidAccountId().equals(request.getToPlaidAccountId())) {
            throw new RuntimeException("Source and destination accounts must be different");
        }

        String normalizedFrequency = request.getFrequency().trim().toLowerCase(Locale.US);
        if (!ALLOWED_FREQUENCIES.contains(normalizedFrequency)) {
            throw new RuntimeException("Frequency must be one of: weekly, biweekly, monthly");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        Bank_Accounts fromAccount = bankAccountsRepository.findByPlaidAccountId(request.getFromPlaidAccountId())
                .orElseThrow(() -> new RuntimeException("Source account not found"));
        Bank_Accounts toAccount = bankAccountsRepository.findByPlaidAccountId(request.getToPlaidAccountId())
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (!fromAccount.getUser().getId().equals(user.getId()) || !toAccount.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized: account does not belong to user");
        }

        RecurringTransfer recurringTransfer = new RecurringTransfer();
        recurringTransfer.setUser(user);
        recurringTransfer.setFromPlaidAccountId(request.getFromPlaidAccountId());
        recurringTransfer.setToPlaidAccountId(request.getToPlaidAccountId());
        recurringTransfer.setAmount(request.getAmount());
        recurringTransfer.setFrequency(normalizedFrequency);
        recurringTransfer.setStartDate(request.getStartDate());
        recurringTransfer.setNote(request.getNote() != null ? request.getNote().trim() : null);
        recurringTransfer.setStatus("active");

        RecurringTransfer saved = recurringTransferRepository.save(recurringTransfer);
        return RecurringTransferResponseDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<RecurringTransferResponseDto> getRecurringTransfers(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        return recurringTransferRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(RecurringTransferResponseDto::from)
                .toList();
    }
}
