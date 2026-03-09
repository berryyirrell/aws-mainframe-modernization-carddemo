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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private CardRepository cardRepository;
    @Mock
    private CardXrefRepository cardXrefRepository;
    @Mock
    private TransactionTypeRepository transactionTypeRepository;
    @Mock
    private TransactionCategoryRepository transactionCategoryRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction testTransaction;
    private Account testAccount;
    private Card testCard;
    private CardXref testXref;
    private TransactionType testTranType;
    private TransactionCategory testTranCat;

    @BeforeEach
    void setUp() {
        testTransaction = new Transaction();
        testTransaction.setTranId("0000000000000001");
        testTransaction.setTranTypeCd("01");
        testTransaction.setTranCatCd(1);
        testTransaction.setTranSource("ONLINE");
        testTransaction.setTranDesc("TEST PURCHASE");
        testTransaction.setTranAmt(new BigDecimal("45.67"));
        testTransaction.setTranCardNum("4111111111111111");

        testAccount = new Account();
        testAccount.setAcctId("00000000001");
        testAccount.setActiveStatus("Y");
        testAccount.setCurrentBalance(new BigDecimal("1500.00"));
        testAccount.setCurrentCycleCredit(BigDecimal.ZERO);
        testAccount.setCurrentCycleDebit(BigDecimal.ZERO);

        testCard = new Card();
        testCard.setCardNum("4111111111111111");
        testCard.setCardAcctId("00000000001");
        testCard.setCardActiveStatus("Y");

        testXref = new CardXref();
        testXref.setXrefCardNum("4111111111111111");
        testXref.setXrefCustId("000000001");
        testXref.setXrefAcctId("00000000001");

        testTranType = new TransactionType();
        testTranType.setTranTypeCd("01");
        testTranType.setTranTypeDesc("Purchase");

        testTranCat = new TransactionCategory();
        testTranCat.setTranTypeCd("01");
        testTranCat.setTranCatCd(1);
        testTranCat.setTranCatDesc("Grocery");
    }

    @Test
    void listTransactions_noFilter() {
        Page<Transaction> page = new PageImpl<>(List.of(testTransaction));
        when(transactionRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResponse<Transaction> result = transactionService.listTransactions(null, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void listTransactions_withStartId() {
        Page<Transaction> page = new PageImpl<>(List.of(testTransaction));
        when(transactionRepository.findByTranIdGreaterThanEqual(eq("0000000000000001"), any(Pageable.class)))
                .thenReturn(page);

        PagedResponse<Transaction> result = transactionService.listTransactions("0000000000000001", 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void listTransactions_invalidStartId() {
        assertThrows(ValidationException.class,
                () -> transactionService.listTransactions("ABC", 0, 10));
    }

    @Test
    void listTransactions_defaultSize() {
        Page<Transaction> page = new PageImpl<>(List.of(testTransaction));
        when(transactionRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResponse<Transaction> result = transactionService.listTransactions(null, 0, 0);
        assertNotNull(result);
    }

    @Test
    void viewTransaction_success() {
        when(transactionRepository.findById("0000000000000001")).thenReturn(Optional.of(testTransaction));

        Transaction result = transactionService.viewTransaction("0000000000000001");

        assertEquals(testTransaction, result);
    }

    @Test
    void viewTransaction_notFound() {
        when(transactionRepository.findById("9999999999999999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.viewTransaction("9999999999999999"));
    }

    @Test
    void viewTransaction_invalidId() {
        assertThrows(ValidationException.class,
                () -> transactionService.viewTransaction("ABC"));
    }

    @Test
    void addTransaction_pendingConfirmation() {
        when(transactionTypeRepository.findById("01")).thenReturn(Optional.of(testTranType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(testTranCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardXrefRepository.findById("4111111111111111")).thenReturn(Optional.of(testXref));
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("45.67"));
        request.setConfirmed(false);

        Map<String, Object> result = transactionService.addTransaction(request);

        assertEquals("PENDING_CONFIRMATION", result.get("status"));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void addTransaction_confirmed_debit() {
        when(transactionTypeRepository.findById("01")).thenReturn(Optional.of(testTranType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(testTranCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardXrefRepository.findById("4111111111111111")).thenReturn(Optional.of(testXref));
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.of(testTransaction));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("45.67"));
        request.setTranDesc("TEST PURCHASE");
        request.setTranMerchantId(100001L);
        request.setTranMerchantName("SUPERMART");
        request.setTranMerchantCity("NEW YORK");
        request.setTranMerchantZip("10001");
        request.setConfirmed(true);

        Map<String, Object> result = transactionService.addTransaction(request);

        assertEquals("SUCCESS", result.get("status"));
        verify(transactionRepository).save(any(Transaction.class));
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void addTransaction_confirmed_credit() {
        TransactionType returnType = new TransactionType();
        returnType.setTranTypeCd("02");
        returnType.setTranTypeDesc("Return");

        TransactionCategory returnCat = new TransactionCategory();
        returnCat.setTranTypeCd("02");
        returnCat.setTranCatCd(1);

        when(transactionTypeRepository.findById("02")).thenReturn(Optional.of(returnType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(returnCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardXrefRepository.findById("4111111111111111")).thenReturn(Optional.of(testXref));
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.of(testTransaction));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("02");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("20.00"));
        request.setConfirmed(true);

        Map<String, Object> result = transactionService.addTransaction(request);

        assertEquals("SUCCESS", result.get("status"));
        // For credit (type 02), balance should decrease
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void addTransaction_emptyCardNum() {
        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("10.00"));

        assertThrows(ValidationException.class,
                () -> transactionService.addTransaction(request));
    }

    @Test
    void addTransaction_nullAmount() {
        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(null);

        assertThrows(ValidationException.class,
                () -> transactionService.addTransaction(request));
    }

    @Test
    void addTransaction_invalidTranType() {
        when(transactionTypeRepository.findById("99")).thenReturn(Optional.empty());

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("99");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("10.00"));

        assertThrows(ValidationException.class,
                () -> transactionService.addTransaction(request));
    }

    @Test
    void addTransaction_invalidTranCategory() {
        when(transactionTypeRepository.findById("01")).thenReturn(Optional.of(testTranType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.empty());

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(9999);
        request.setTranAmt(new BigDecimal("10.00"));

        assertThrows(ValidationException.class,
                () -> transactionService.addTransaction(request));
    }

    @Test
    void addTransaction_inactiveCard() {
        Card inactiveCard = new Card();
        inactiveCard.setCardNum("4111111111111111");
        inactiveCard.setCardActiveStatus("N");

        when(transactionTypeRepository.findById("01")).thenReturn(Optional.of(testTranType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(testTranCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(inactiveCard));

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("10.00"));

        assertThrows(ValidationException.class,
                () -> transactionService.addTransaction(request));
    }

    @Test
    void addTransaction_inactiveAccount() {
        Account inactiveAccount = new Account();
        inactiveAccount.setAcctId("00000000001");
        inactiveAccount.setActiveStatus("N");

        when(transactionTypeRepository.findById("01")).thenReturn(Optional.of(testTranType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(testTranCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardXrefRepository.findById("4111111111111111")).thenReturn(Optional.of(testXref));
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(inactiveAccount));

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("10.00"));

        assertThrows(ValidationException.class,
                () -> transactionService.addTransaction(request));
    }

    @Test
    void addTransaction_cardNotFound() {
        when(transactionTypeRepository.findById("01")).thenReturn(Optional.of(testTranType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(testTranCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.empty());

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("10.00"));

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.addTransaction(request));
    }

    @Test
    void addTransaction_xrefNotFound() {
        when(transactionTypeRepository.findById("01")).thenReturn(Optional.of(testTranType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(testTranCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardXrefRepository.findById("4111111111111111")).thenReturn(Optional.empty());

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("10.00"));

        assertThrows(ValidationException.class,
                () -> transactionService.addTransaction(request));
    }

    @Test
    void generateNextTransactionId_withExisting() {
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.of(testTransaction));

        String nextId = transactionService.generateNextTransactionId();

        assertEquals("0000000000000002", nextId);
    }

    @Test
    void generateNextTransactionId_noExisting() {
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.empty());

        String nextId = transactionService.generateNextTransactionId();

        assertEquals("0000000000000001", nextId);
    }

    @Test
    void generateNextTransactionId_nonNumericExisting() {
        Transaction badTran = new Transaction();
        badTran.setTranId("ABCDEF");
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.of(badTran));

        String nextId = transactionService.generateNextTransactionId();

        assertEquals("0000000000000001", nextId);
    }

    @Test
    void listTransactionsByCard_success() {
        when(transactionRepository.findByTranCardNum("4111111111111111"))
                .thenReturn(List.of(testTransaction));

        List<Transaction> result = transactionService.listTransactionsByCard("4111111111111111");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void listTransactionsByCard_invalidCardNum() {
        assertThrows(ValidationException.class,
                () -> transactionService.listTransactionsByCard("ABC"));
    }

    @Test
    void addTransaction_withCustomTimestamp() {
        when(transactionTypeRepository.findById("01")).thenReturn(Optional.of(testTranType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(testTranCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardXrefRepository.findById("4111111111111111")).thenReturn(Optional.of(testXref));
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("10.00"));
        request.setTranOrigTs("2024-01-01-10.00.00.000000");
        request.setConfirmed(true);

        Map<String, Object> result = transactionService.addTransaction(request);
        assertEquals("SUCCESS", result.get("status"));
    }

    @Test
    void addTransaction_paymentType04_credit() {
        TransactionType paymentType = new TransactionType();
        paymentType.setTranTypeCd("04");
        paymentType.setTranTypeDesc("Payment");

        TransactionCategory payCat = new TransactionCategory();
        payCat.setTranTypeCd("04");
        payCat.setTranCatCd(1);

        when(transactionTypeRepository.findById("04")).thenReturn(Optional.of(paymentType));
        when(transactionCategoryRepository.findById(any(TransactionCategoryId.class))).thenReturn(Optional.of(payCat));
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardXrefRepository.findById("4111111111111111")).thenReturn(Optional.of(testXref));
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("04");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("100.00"));
        request.setConfirmed(true);

        Map<String, Object> result = transactionService.addTransaction(request);
        assertEquals("SUCCESS", result.get("status"));
    }
}
