package com.cardemo.service;

import com.cardemo.dto.AccountUpdateRequest;
import com.cardemo.dto.PagedResponse;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.Account;
import com.cardemo.model.CardXref;
import com.cardemo.model.Customer;
import com.cardemo.repository.AccountRepository;
import com.cardemo.repository.CardXrefRepository;
import com.cardemo.repository.CustomerRepository;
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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private CardXrefRepository cardXrefRepository;
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AccountService accountService;

    private Account testAccount;
    private Customer testCustomer;
    private CardXref testXref;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setAcctId("00000000001");
        testAccount.setActiveStatus("Y");
        testAccount.setCurrentBalance(new BigDecimal("1500.00"));
        testAccount.setCreditLimit(new BigDecimal("5000.00"));
        testAccount.setCashCreditLimit(new BigDecimal("1500.00"));
        testAccount.setOpenDate("2020-01-15");
        testAccount.setExpirationDate("2025-01-15");
        testAccount.setReissueDate("2024-01-15");
        testAccount.setCurrentCycleCredit(BigDecimal.ZERO);
        testAccount.setCurrentCycleDebit(BigDecimal.ZERO);
        testAccount.setGroupId("GROUP01");

        testCustomer = new Customer();
        testCustomer.setCustId("000000001");
        testCustomer.setCustFirstName("JOHN");
        testCustomer.setCustLastName("DOE");

        testXref = new CardXref();
        testXref.setXrefCardNum("4111111111111111");
        testXref.setXrefCustId("000000001");
        testXref.setXrefAcctId("00000000001");
    }

    @Test
    void viewAccount_success() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(cardXrefRepository.findAllByXrefAcctId("00000000001")).thenReturn(List.of(testXref));
        when(customerRepository.findById("000000001")).thenReturn(Optional.of(testCustomer));

        Map<String, Object> result = accountService.viewAccount("00000000001");

        assertNotNull(result);
        assertEquals(testAccount, result.get("account"));
        assertEquals(testXref, result.get("cardXref"));
        assertEquals(testCustomer, result.get("customer"));
    }

    @Test
    void viewAccount_noXref() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(cardXrefRepository.findAllByXrefAcctId("00000000001")).thenReturn(Collections.emptyList());

        Map<String, Object> result = accountService.viewAccount("00000000001");

        assertNotNull(result);
        assertEquals(testAccount, result.get("account"));
        assertNull(result.get("cardXref"));
        assertNull(result.get("customer"));
    }

    @Test
    void viewAccount_notFound() {
        when(accountRepository.findById("99999999999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> accountService.viewAccount("99999999999"));
    }

    @Test
    void viewAccount_invalidId() {
        assertThrows(ValidationException.class,
                () -> accountService.viewAccount("ABC"));
    }

    @Test
    void viewAccount_blankId() {
        assertThrows(ValidationException.class,
                () -> accountService.viewAccount(""));
    }

    @Test
    void listAccounts_success() {
        Page<Account> page = new PageImpl<>(List.of(testAccount));
        when(accountRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResponse<Account> result = accountService.listAccounts(0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testAccount, result.getContent().get(0));
    }

    @Test
    void listAccounts_defaultSize() {
        Page<Account> page = new PageImpl<>(List.of(testAccount));
        when(accountRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResponse<Account> result = accountService.listAccounts(0, 0);

        assertNotNull(result);
    }

    @Test
    void updateAccount_statusChange() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setActiveStatus("N");

        Map<String, Object> result = accountService.updateAccount("00000000001", request);

        assertNotNull(result);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void updateAccount_invalidStatus() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setActiveStatus("X");

        assertThrows(ValidationException.class,
                () -> accountService.updateAccount("00000000001", request));
    }

    @Test
    void updateAccount_invalidDate() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setOpenDate("2024-13-01");

        assertThrows(ValidationException.class,
                () -> accountService.updateAccount("00000000001", request));
    }

    @Test
    void updateAccount_validDate() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setOpenDate("2024-06-15");

        Map<String, Object> result = accountService.updateAccount("00000000001", request);
        assertNotNull(result);
    }

    @Test
    void updateAccount_withCustomer() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(customerRepository.findById("000000001")).thenReturn(Optional.of(testCustomer));
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setCustId("000000001");
        request.setCustFirstName("JANE");

        Map<String, Object> result = accountService.updateAccount("00000000001", request);

        assertNotNull(result);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void updateAccount_withInvalidSsn() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(customerRepository.findById("000000001")).thenReturn(Optional.of(testCustomer));

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setCustId("000000001");
        request.setCustSsn("000456789");

        assertThrows(ValidationException.class,
                () -> accountService.updateAccount("00000000001", request));
    }

    @Test
    void updateAccount_withInvalidPhone() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(customerRepository.findById("000000001")).thenReturn(Optional.of(testCustomer));

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setCustId("000000001");
        request.setCustPhoneNum1("1234567890");

        assertThrows(ValidationException.class,
                () -> accountService.updateAccount("00000000001", request));
    }

    @Test
    void updateAccount_withValidPhone() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(customerRepository.findById("000000001")).thenReturn(Optional.of(testCustomer));
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setCustId("000000001");
        request.setCustPhoneNum1("(212)555-1234");

        Map<String, Object> result = accountService.updateAccount("00000000001", request);
        assertNotNull(result);
    }

    @Test
    void updateAccount_balanceFields() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setCurrentBalance(new BigDecimal("2000.00"));
        request.setCreditLimit(new BigDecimal("8000.00"));
        request.setCashCreditLimit(new BigDecimal("2500.00"));
        request.setCurrentCycleCredit(new BigDecimal("100.00"));
        request.setCurrentCycleDebit(new BigDecimal("50.00"));
        request.setAddressZip("20002");
        request.setGroupId("GROUP02");

        Map<String, Object> result = accountService.updateAccount("00000000001", request);
        assertNotNull(result);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void updateAccount_notFound() {
        when(accountRepository.findById("99999999999")).thenReturn(Optional.empty());

        AccountUpdateRequest request = new AccountUpdateRequest();
        assertThrows(ResourceNotFoundException.class,
                () -> accountService.updateAccount("99999999999", request));
    }

    @Test
    void updateAccount_customerNotFound() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(customerRepository.findById("999999999")).thenReturn(Optional.empty());

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setCustId("999999999");

        assertThrows(ResourceNotFoundException.class,
                () -> accountService.updateAccount("00000000001", request));
    }

    @Test
    void getAccount_success() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));

        Account result = accountService.getAccount("00000000001");
        assertEquals(testAccount, result);
    }

    @Test
    void getAccount_notFound() {
        when(accountRepository.findById("99999999999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> accountService.getAccount("99999999999"));
    }

    @Test
    void updateAccount_withAllCustomerFields() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(customerRepository.findById("000000001")).thenReturn(Optional.of(testCustomer));
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setCustId("000000001");
        request.setCustFirstName("JANE");
        request.setCustMiddleName("M");
        request.setCustLastName("DOE");
        request.setCustAddrLine1("123 NEW ST");
        request.setCustAddrLine2("SUITE 100");
        request.setCustAddrLine3("FLOOR 2");
        request.setCustAddrStateCd("CA");
        request.setCustAddrCountryCd("US");
        request.setCustAddrZip("90001");
        request.setCustPhoneNum1("(310)555-1234");
        request.setCustPhoneNum2("(310)555-5678");
        request.setCustSsn("123456789");
        request.setCustDob("1990-01-01");
        request.setCustGovtIssuedId("G12345");
        request.setCustEftAccountId("EFT001");
        request.setCustFicoCreditScore(800);

        Map<String, Object> result = accountService.updateAccount("00000000001", request);
        assertNotNull(result);
        assertNotNull(result.get("customer"));
    }

    @Test
    void updateAccount_expirationAndReissueDates() {
        when(accountRepository.findById("00000000001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setExpirationDate("2026-12-31");
        request.setReissueDate("2025-12-31");

        Map<String, Object> result = accountService.updateAccount("00000000001", request);
        assertNotNull(result);
    }
}
