package com.cardemo.service;

import com.cardemo.dto.PagedResponse;
import com.cardemo.dto.TransactionAddRequest;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.Account;
import com.cardemo.model.Card;
import com.cardemo.model.CardXref;
import com.cardemo.model.Transaction;
import com.cardemo.model.TransactionCategory;
import com.cardemo.model.TransactionCategoryId;
import com.cardemo.model.TransactionType;
import com.cardemo.repository.AccountRepository;
import com.cardemo.repository.CardRepository;
import com.cardemo.repository.CardXrefRepository;
import com.cardemo.repository.TransactionCategoryRepository;
import com.cardemo.repository.TransactionRepository;
import com.cardemo.repository.TransactionTypeRepository;
import com.cardemo.validation.CardDemoValidator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Transaction service - maps to COTRN00C (List), COTRN01C (View), COTRN02C (Add).
 * Preserves all COBOL business logic for transaction operations.
 */
@Service
public class TransactionService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd-HH.mm.ss.SSSSSS");

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final CardXrefRepository cardXrefRepository;
    private final TransactionTypeRepository transactionTypeRepository;
    private final TransactionCategoryRepository transactionCategoryRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository,
                              CardRepository cardRepository,
                              CardXrefRepository cardXrefRepository,
                              TransactionTypeRepository transactionTypeRepository,
                              TransactionCategoryRepository transactionCategoryRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.cardRepository = cardRepository;
        this.cardXrefRepository = cardXrefRepository;
        this.transactionTypeRepository = transactionTypeRepository;
        this.transactionCategoryRepository = transactionCategoryRepository;
    }

    /**
     * List transactions with pagination - mirrors COTRN00C.
     * COBOL logic:
     * 1. Validate tranId is numeric if provided
     * 2. STARTBR TRANSACT using tranId as key (or start from first)
     * 3. READNEXT/READPREV for forward/backward paging
     * 4. Display up to 10 transactions per page
     */
    public PagedResponse<Transaction> listTransactions(String startTranId, int page, int size) {
        if (size <= 0) size = DEFAULT_PAGE_SIZE;

        Page<Transaction> tranPage;
        if (startTranId != null && !startTranId.isBlank()) {
            CardDemoValidator.validateTransactionId(startTranId);
            tranPage = transactionRepository.findByTranIdGreaterThanEqual(
                    startTranId, PageRequest.of(page, size, Sort.by("tranId")));
        } else {
            tranPage = transactionRepository.findAll(
                    PageRequest.of(page, size, Sort.by("tranId")));
        }

        return new PagedResponse<>(
                tranPage.getContent(),
                tranPage.getNumber(),
                tranPage.getSize(),
                tranPage.getTotalElements(),
                tranPage.getTotalPages(),
                tranPage.hasNext(),
                tranPage.hasPrevious()
        );
    }

    /**
     * View transaction details - mirrors COTRN01C PROCESS-ENTER-KEY.
     * COBOL logic:
     * 1. Validate tranId is numeric and non-blank
     * 2. READ TRANSACT using tranId as key
     * 3. Return all transaction fields
     */
    public Transaction viewTransaction(String tranId) {
        CardDemoValidator.validateTransactionId(tranId);
        return transactionRepository.findById(tranId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "tranId", tranId));
    }

    /**
     * Add new transaction - mirrors COTRN02C PROCESS-ENTER-KEY.
     * Full COBOL business logic:
     * 1. Validate all required fields
     * 2. Validate transaction type and category exist in reference files
     * 3. Validate card number exists and is active
     * 4. Validate account exists via cross-reference
     * 5. Generate next transaction ID (max ID + 1)
     * 6. Compute timestamps
     * 7. Write transaction record
     * 8. Update account balance (debit/credit based on type)
     *
     * Requires confirmation (mirrors COBOL CONFIRM-ACTION logic):
     * If not confirmed, returns preview. If confirmed, processes the transaction.
     */
    @Transactional
    public Map<String, Object> addTransaction(TransactionAddRequest request) {
        // Validate required fields - mirrors COBOL individual field validation
        CardDemoValidator.validateRequired(request.getCardNum(), "Card Number");
        CardDemoValidator.validateCardNumber(request.getCardNum());
        CardDemoValidator.validateTransactionTypeCd(request.getTranTypeCd());
        CardDemoValidator.validateTransactionCatCd(request.getTranCatCd());

        if (request.getTranAmt() == null) {
            throw new ValidationException("Amount can NOT be empty...");
        }

        // Validate transaction type exists - mirrors COBOL READ TRNTYPE-FILE
        TransactionType tranType = transactionTypeRepository.findById(request.getTranTypeCd())
                .orElseThrow(() -> new ValidationException("Transaction type does not exist"));

        // Validate transaction category exists - mirrors COBOL READ TRNCAT-FILE
        TransactionCategoryId catId = new TransactionCategoryId(request.getTranTypeCd(), request.getTranCatCd());
        transactionCategoryRepository.findById(catId)
                .orElseThrow(() -> new ValidationException("Transaction category does not exist for type"));

        // Validate card exists - mirrors COBOL READ CARDFILE
        Card card = cardRepository.findById(request.getCardNum())
                .orElseThrow(() -> new ResourceNotFoundException("Card", "cardNum", request.getCardNum()));

        if (!"Y".equals(card.getCardActiveStatus())) {
            throw new ValidationException("Card is not active");
        }

        // Validate account via cross-reference - mirrors COBOL READ CCXREF
        CardXref xref = cardXrefRepository.findById(request.getCardNum())
                .orElseThrow(() -> new ValidationException("Card cross-reference not found"));

        String acctId = xref.getXrefAcctId();
        Account account = accountRepository.findById(acctId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "acctId", acctId));

        if (!"Y".equals(account.getActiveStatus())) {
            throw new ValidationException("Account is not active");
        }

        Map<String, Object> result = new LinkedHashMap<>();

        // If not confirmed, return preview - mirrors COBOL CONFIRM-ACTION
        if (!request.isConfirmed()) {
            result.put("status", "PENDING_CONFIRMATION");
            result.put("message", "Transaction ready for confirmation");
            result.put("acctId", acctId);
            result.put("cardNum", request.getCardNum());
            result.put("tranTypeCd", request.getTranTypeCd());
            result.put("tranCatCd", request.getTranCatCd());
            result.put("tranAmt", request.getTranAmt());
            return result;
        }

        // Generate next transaction ID - mirrors COBOL logic of reading last record
        String nextTranId = generateNextTransactionId();

        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setTranId(nextTranId);
        transaction.setTranTypeCd(request.getTranTypeCd());
        transaction.setTranCatCd(request.getTranCatCd());
        transaction.setTranSource(request.getTranSource() != null ? request.getTranSource() : "ONLINE");
        transaction.setTranDesc(request.getTranDesc());
        transaction.setTranAmt(request.getTranAmt());
        transaction.setTranCardNum(request.getCardNum());
        transaction.setTranMerchantId(request.getTranMerchantId());
        transaction.setTranMerchantName(request.getTranMerchantName());
        transaction.setTranMerchantCity(request.getTranMerchantCity());
        transaction.setTranMerchantZip(request.getTranMerchantZip());

        // Set timestamps - mirrors COBOL EXEC CICS ASKTIME / FORMATTIME
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        transaction.setTranOrigTs(request.getTranOrigTs() != null ? request.getTranOrigTs() : timestamp);
        transaction.setTranProcTs(timestamp);

        Transaction savedTransaction = transactionRepository.save(transaction);

        // Update account balance - mirrors COBOL balance adjustment logic
        // Debit transactions subtract from balance, credit transactions add
        updateAccountBalance(account, request.getTranAmt(), request.getTranTypeCd());

        result.put("status", "SUCCESS");
        result.put("message", "Transaction processed successfully");
        result.put("transaction", savedTransaction);
        return result;
    }

    /**
     * Generate next transaction ID by incrementing the highest existing ID.
     * Mirrors COBOL pattern of reading last key and adding 1.
     */
    String generateNextTransactionId() {
        Optional<Transaction> lastTransaction = transactionRepository.findFirstByOrderByTranIdDesc();
        if (lastTransaction.isPresent()) {
            try {
                long lastId = Long.parseLong(lastTransaction.get().getTranId().trim());
                return String.format("%016d", lastId + 1);
            } catch (NumberFormatException e) {
                return "0000000000000001";
            }
        }
        return "0000000000000001";
    }

    /**
     * Update account balance based on transaction.
     * Mirrors COBOL account balance update logic in CBTRN01C (batch posting).
     * Type "01" = Purchase (debit), Type "02" = Return (credit), etc.
     */
    private void updateAccountBalance(Account account, BigDecimal amount, String tranTypeCd) {
        BigDecimal currentBalance = account.getCurrentBalance() != null
                ? account.getCurrentBalance() : BigDecimal.ZERO;

        // For purchase-type transactions (type 01, 03, 05), increase balance (debit)
        // For return/payment transactions (type 02, 04), decrease balance (credit)
        if ("02".equals(tranTypeCd) || "04".equals(tranTypeCd)) {
            // Credit transaction - reduce balance
            account.setCurrentBalance(currentBalance.subtract(amount.abs()));
            BigDecimal cycleCredit = account.getCurrentCycleCredit() != null
                    ? account.getCurrentCycleCredit() : BigDecimal.ZERO;
            account.setCurrentCycleCredit(cycleCredit.add(amount.abs()));
        } else {
            // Debit transaction - increase balance
            account.setCurrentBalance(currentBalance.add(amount.abs()));
            BigDecimal cycleDebit = account.getCurrentCycleDebit() != null
                    ? account.getCurrentCycleDebit() : BigDecimal.ZERO;
            account.setCurrentCycleDebit(cycleDebit.add(amount.abs()));
        }

        accountRepository.save(account);
    }

    /**
     * List transactions by card number.
     */
    public List<Transaction> listTransactionsByCard(String cardNum) {
        CardDemoValidator.validateCardNumber(cardNum);
        return transactionRepository.findByTranCardNum(cardNum);
    }
}
