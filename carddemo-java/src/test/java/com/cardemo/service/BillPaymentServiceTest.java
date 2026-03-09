package com.cardemo.service;

import com.cardemo.dto.BillPaymentRequest;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.Account;
import com.cardemo.model.Transaction;
import com.cardemo.repository.AccountRepository;
import com.cardemo.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillPaymentServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private BillPaymentService billPaymentService;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setAcctId("00000000001");
        testAccount.setActiveStatus("Y");
        testAccount.setCurrentBalance(new BigDecimal("1500.00"));
        testAccount.setCurrentCycleCredit(BigDecimal.ZERO);
        testAccount.setCurrentCycleDebit(BigDecimal.ZERO);
    }

    @Test
    void getBillPaymentDetails_success() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));

        Map<String, Object> result = billPaymentService.getBillPaymentDetails("00000000001");

        assertNotNull(result);
        assertEquals("00000000001", result.get("acctId"));
        assertEquals(new BigDecimal("1500.00"), result.get("currentBalance"));
        assertEquals("Y", result.get("activeStatus"));
    }

    @Test
    void getBillPaymentDetails_notFound() {
        when(accountRepository.findById("99999999999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> billPaymentService.getBillPaymentDetails("99999999999"));
    }

    @Test
    void getBillPaymentDetails_invalidAcctId() {
        assertThrows(ValidationException.class,
                () -> billPaymentService.getBillPaymentDetails("ABC"));
    }

    @Test
    void processBillPayment_pendingConfirmation() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));

        BillPaymentRequest request = new BillPaymentRequest("00000000001", false);

        Map<String, Object> result = billPaymentService.processBillPayment(request);

        assertEquals("PENDING_CONFIRMATION", result.get("status"));
        assertEquals(new BigDecimal("1500.00"), result.get("paymentAmount"));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void processBillPayment_confirmed() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);

        Map<String, Object> result = billPaymentService.processBillPayment(request);

        assertEquals("SUCCESS", result.get("status"));
        assertEquals(new BigDecimal("1500.00"), result.get("previousBalance"));
        assertEquals(BigDecimal.ZERO, result.get("newBalance"));
        verify(transactionRepository).save(any(Transaction.class));
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void processBillPayment_inactiveAccount() {
        Account inactiveAccount = new Account();
        inactiveAccount.setAcctId("00000000001");
        inactiveAccount.setActiveStatus("N");
        inactiveAccount.setCurrentBalance(new BigDecimal("100.00"));

        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(inactiveAccount));

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);

        assertThrows(ValidationException.class,
                () -> billPaymentService.processBillPayment(request));
    }

    @Test
    void processBillPayment_zeroBalance() {
        Account zeroBalanceAccount = new Account();
        zeroBalanceAccount.setAcctId("00000000001");
        zeroBalanceAccount.setActiveStatus("Y");
        zeroBalanceAccount.setCurrentBalance(BigDecimal.ZERO);

        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(zeroBalanceAccount));

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);

        assertThrows(ValidationException.class,
                () -> billPaymentService.processBillPayment(request));
    }

    @Test
    void processBillPayment_negativeBalance() {
        Account negativeBalanceAccount = new Account();
        negativeBalanceAccount.setAcctId("00000000001");
        negativeBalanceAccount.setActiveStatus("Y");
        negativeBalanceAccount.setCurrentBalance(new BigDecimal("-100.00"));

        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(negativeBalanceAccount));

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);

        assertThrows(ValidationException.class,
                () -> billPaymentService.processBillPayment(request));
    }

    @Test
    void processBillPayment_nullBalance() {
        Account nullBalanceAccount = new Account();
        nullBalanceAccount.setAcctId("00000000001");
        nullBalanceAccount.setActiveStatus("Y");
        nullBalanceAccount.setCurrentBalance(null);

        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(nullBalanceAccount));

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);

        assertThrows(ValidationException.class,
                () -> billPaymentService.processBillPayment(request));
    }

    @Test
    void processBillPayment_accountNotFound() {
        when(accountRepository.findById("99999999999")).thenReturn(Optional.empty());

        BillPaymentRequest request = new BillPaymentRequest("99999999999", true);

        assertThrows(ResourceNotFoundException.class,
                () -> billPaymentService.processBillPayment(request));
    }

    @Test
    void processBillPayment_updatesCurrentCycleCredit() {
        testAccount.setCurrentCycleCredit(new BigDecimal("200.00"));

        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account saved = invocation.getArgument(0);
            assertEquals(BigDecimal.ZERO, saved.getCurrentBalance());
            assertEquals(new BigDecimal("1700.00"), saved.getCurrentCycleCredit());
            return saved;
        });

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);
        billPaymentService.processBillPayment(request);
    }

    @Test
    void processBillPayment_nullCycleCredit() {
        testAccount.setCurrentCycleCredit(null);

        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findFirstByOrderByTranIdDesc()).thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);

        Map<String, Object> result = billPaymentService.processBillPayment(request);
        assertEquals("SUCCESS", result.get("status"));
    }
}
