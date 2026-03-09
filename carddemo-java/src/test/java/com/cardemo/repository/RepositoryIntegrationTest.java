package com.cardemo.repository;

import com.cardemo.model.Account;
import com.cardemo.model.Card;
import com.cardemo.model.CardXref;
import com.cardemo.model.Customer;
import com.cardemo.model.Transaction;
import com.cardemo.model.TransactionCategory;
import com.cardemo.model.TransactionCategoryId;
import com.cardemo.model.TransactionType;
import com.cardemo.model.UserSecurity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for all JPA repositories using H2 in-memory database.
 * Tests CRUD operations and custom query methods.
 */
@DataJpaTest
@ActiveProfiles("test")
class RepositoryIntegrationTest {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private CardXrefRepository cardXrefRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserSecurityRepository userSecurityRepository;
    @Autowired
    private TransactionTypeRepository transactionTypeRepository;
    @Autowired
    private TransactionCategoryRepository transactionCategoryRepository;

    // ========== Account Repository ==========

    @Test
    void accountRepository_saveAndFind() {
        Account account = createTestAccount("00000000001");
        accountRepository.save(account);

        Optional<Account> found = accountRepository.findById("00000000001");
        assertTrue(found.isPresent());
        assertEquals("Y", found.get().getActiveStatus());
        assertEquals(new BigDecimal("1500.00"), found.get().getCurrentBalance());
    }

    @Test
    void accountRepository_findByActiveStatus() {
        accountRepository.save(createTestAccount("00000000001"));

        Account inactive = createTestAccount("00000000002");
        inactive.setActiveStatus("N");
        accountRepository.save(inactive);

        List<Account> active = accountRepository.findByActiveStatus("Y");
        assertEquals(1, active.size());

        List<Account> inactiveList = accountRepository.findByActiveStatus("N");
        assertEquals(1, inactiveList.size());
    }

    @Test
    void accountRepository_findByAcctIdGreaterThanEqual() {
        accountRepository.save(createTestAccount("00000000001"));
        accountRepository.save(createTestAccount("00000000002"));
        accountRepository.save(createTestAccount("00000000003"));

        Page<Account> page = accountRepository.findByAcctIdGreaterThanEqual(
                "00000000002", PageRequest.of(0, 10, Sort.by("acctId")));

        assertEquals(2, page.getTotalElements());
    }

    @Test
    void accountRepository_findByGroupId() {
        Account acct1 = createTestAccount("00000000001");
        acct1.setGroupId("GROUP01");
        accountRepository.save(acct1);

        Account acct2 = createTestAccount("00000000002");
        acct2.setGroupId("GROUP02");
        accountRepository.save(acct2);

        List<Account> group1 = accountRepository.findByGroupId("GROUP01");
        assertEquals(1, group1.size());
    }

    @Test
    void accountRepository_update() {
        Account account = createTestAccount("00000000001");
        accountRepository.save(account);

        account.setCurrentBalance(new BigDecimal("2000.00"));
        account.setActiveStatus("N");
        accountRepository.save(account);

        Account updated = accountRepository.findById("00000000001").orElseThrow();
        assertEquals(new BigDecimal("2000.00"), updated.getCurrentBalance());
        assertEquals("N", updated.getActiveStatus());
    }

    @Test
    void accountRepository_delete() {
        Account account = createTestAccount("00000000001");
        accountRepository.save(account);

        accountRepository.deleteById("00000000001");

        assertFalse(accountRepository.findById("00000000001").isPresent());
    }

    // ========== Card Repository ==========

    @Test
    void cardRepository_saveAndFind() {
        Card card = createTestCard("4111111111111111", "00000000001");
        cardRepository.save(card);

        Optional<Card> found = cardRepository.findById("4111111111111111");
        assertTrue(found.isPresent());
        assertEquals("00000000001", found.get().getCardAcctId());
    }

    @Test
    void cardRepository_findByCardAcctId() {
        cardRepository.save(createTestCard("4111111111111111", "00000000001"));
        cardRepository.save(createTestCard("4222222222222222", "00000000001"));
        cardRepository.save(createTestCard("4333333333333333", "00000000002"));

        List<Card> cards = cardRepository.findByCardAcctId("00000000001");
        assertEquals(2, cards.size());
    }

    @Test
    void cardRepository_findByCardAcctIdPaged() {
        cardRepository.save(createTestCard("4111111111111111", "00000000001"));
        cardRepository.save(createTestCard("4222222222222222", "00000000001"));

        Page<Card> page = cardRepository.findByCardAcctId(
                "00000000001", PageRequest.of(0, 1, Sort.by("cardNum")));

        assertEquals(2, page.getTotalElements());
        assertEquals(1, page.getContent().size());
        assertTrue(page.hasNext());
    }

    @Test
    void cardRepository_findByCardNumGreaterThanEqual() {
        cardRepository.save(createTestCard("4111111111111111", "00000000001"));
        cardRepository.save(createTestCard("4222222222222222", "00000000002"));

        Page<Card> page = cardRepository.findByCardNumGreaterThanEqual(
                "4200000000000000", PageRequest.of(0, 10, Sort.by("cardNum")));

        assertEquals(1, page.getTotalElements());
    }

    // ========== CardXref Repository ==========

    @Test
    void cardXrefRepository_saveAndFind() {
        CardXref xref = new CardXref();
        xref.setXrefCardNum("4111111111111111");
        xref.setXrefCustId("000000001");
        xref.setXrefAcctId("00000000001");
        cardXrefRepository.save(xref);

        Optional<CardXref> found = cardXrefRepository.findById("4111111111111111");
        assertTrue(found.isPresent());
        assertEquals("000000001", found.get().getXrefCustId());
    }

    @Test
    void cardXrefRepository_findByXrefAcctId() {
        CardXref xref1 = new CardXref();
        xref1.setXrefCardNum("4111111111111111");
        xref1.setXrefCustId("000000001");
        xref1.setXrefAcctId("00000000001");
        cardXrefRepository.save(xref1);

        Optional<CardXref> found = cardXrefRepository.findByXrefAcctId("00000000001");
        assertTrue(found.isPresent());
    }

    @Test
    void cardXrefRepository_findAllByXrefAcctId() {
        CardXref xref1 = new CardXref();
        xref1.setXrefCardNum("4111111111111111");
        xref1.setXrefCustId("000000001");
        xref1.setXrefAcctId("00000000001");
        cardXrefRepository.save(xref1);

        CardXref xref2 = new CardXref();
        xref2.setXrefCardNum("4222222222222222");
        xref2.setXrefCustId("000000001");
        xref2.setXrefAcctId("00000000001");
        cardXrefRepository.save(xref2);

        List<CardXref> xrefs = cardXrefRepository.findAllByXrefAcctId("00000000001");
        assertEquals(2, xrefs.size());
    }

    @Test
    void cardXrefRepository_findByXrefCustId() {
        CardXref xref = new CardXref();
        xref.setXrefCardNum("4111111111111111");
        xref.setXrefCustId("000000001");
        xref.setXrefAcctId("00000000001");
        cardXrefRepository.save(xref);

        Optional<CardXref> found = cardXrefRepository.findByXrefCustId("000000001");
        assertTrue(found.isPresent());
    }

    // ========== Customer Repository ==========

    @Test
    void customerRepository_saveAndFind() {
        Customer customer = createTestCustomer("000000001");
        customerRepository.save(customer);

        Optional<Customer> found = customerRepository.findById("000000001");
        assertTrue(found.isPresent());
        assertEquals("JOHN", found.get().getCustFirstName());
    }

    @Test
    void customerRepository_findByCustSsn() {
        customerRepository.save(createTestCustomer("000000001"));

        List<Customer> found = customerRepository.findByCustSsn("123456789");
        assertEquals(1, found.size());
    }

    @Test
    void customerRepository_findByCustLastName() {
        customerRepository.save(createTestCustomer("000000001"));

        List<Customer> found = customerRepository.findByCustLastName("DOE");
        assertEquals(1, found.size());
    }

    @Test
    void customerRepository_update() {
        Customer customer = createTestCustomer("000000001");
        customerRepository.save(customer);

        customer.setCustFirstName("JANE");
        customer.setCustFicoCreditScore(800);
        customerRepository.save(customer);

        Customer updated = customerRepository.findById("000000001").orElseThrow();
        assertEquals("JANE", updated.getCustFirstName());
        assertEquals(800, updated.getCustFicoCreditScore());
    }

    // ========== Transaction Repository ==========

    @Test
    void transactionRepository_saveAndFind() {
        Transaction tran = createTestTransaction("0000000000000001");
        transactionRepository.save(tran);

        Optional<Transaction> found = transactionRepository.findById("0000000000000001");
        assertTrue(found.isPresent());
        assertEquals(new BigDecimal("45.67"), found.get().getTranAmt());
    }

    @Test
    void transactionRepository_findByTranCardNum() {
        transactionRepository.save(createTestTransaction("0000000000000001"));

        List<Transaction> found = transactionRepository.findByTranCardNum("4111111111111111");
        assertEquals(1, found.size());
    }

    @Test
    void transactionRepository_findByTranIdGreaterThanEqual() {
        transactionRepository.save(createTestTransaction("0000000000000001"));
        transactionRepository.save(createTestTransaction("0000000000000002"));
        transactionRepository.save(createTestTransaction("0000000000000003"));

        Page<Transaction> page = transactionRepository.findByTranIdGreaterThanEqual(
                "0000000000000002", PageRequest.of(0, 10, Sort.by("tranId")));

        assertEquals(2, page.getTotalElements());
    }

    @Test
    void transactionRepository_findFirstByOrderByTranIdDesc() {
        transactionRepository.save(createTestTransaction("0000000000000001"));
        transactionRepository.save(createTestTransaction("0000000000000003"));
        transactionRepository.save(createTestTransaction("0000000000000002"));

        Optional<Transaction> last = transactionRepository.findFirstByOrderByTranIdDesc();
        assertTrue(last.isPresent());
        assertEquals("0000000000000003", last.get().getTranId());
    }

    // ========== UserSecurity Repository ==========

    @Test
    void userSecurityRepository_saveAndFind() {
        UserSecurity user = createTestUser("USER0001", "U");
        userSecurityRepository.save(user);

        Optional<UserSecurity> found = userSecurityRepository.findById("USER0001");
        assertTrue(found.isPresent());
        assertEquals("FIRST", found.get().getUsrFirstName());
        assertTrue(found.get().isRegularUser());
        assertFalse(found.get().isAdmin());
    }

    @Test
    void userSecurityRepository_adminUser() {
        UserSecurity admin = createTestUser("ADMIN001", "A");
        userSecurityRepository.save(admin);

        Optional<UserSecurity> found = userSecurityRepository.findById("ADMIN001");
        assertTrue(found.isPresent());
        assertTrue(found.get().isAdmin());
        assertFalse(found.get().isRegularUser());
    }

    @Test
    void userSecurityRepository_findByUsrType() {
        userSecurityRepository.save(createTestUser("ADMIN001", "A"));
        userSecurityRepository.save(createTestUser("USER0001", "U"));
        userSecurityRepository.save(createTestUser("USER0002", "U"));

        List<UserSecurity> admins = userSecurityRepository.findByUsrType("A");
        assertEquals(1, admins.size());

        List<UserSecurity> users = userSecurityRepository.findByUsrType("U");
        assertEquals(2, users.size());
    }

    @Test
    void userSecurityRepository_findByUsrIdGreaterThanEqual() {
        userSecurityRepository.save(createTestUser("ADMIN001", "A"));
        userSecurityRepository.save(createTestUser("USER0001", "U"));
        userSecurityRepository.save(createTestUser("USER0002", "U"));

        Page<UserSecurity> page = userSecurityRepository.findByUsrIdGreaterThanEqual(
                "USER0001", PageRequest.of(0, 10, Sort.by("usrId")));

        assertEquals(2, page.getTotalElements());
    }

    @Test
    void userSecurityRepository_delete() {
        UserSecurity user = createTestUser("USER0001", "U");
        userSecurityRepository.save(user);

        userSecurityRepository.delete(user);

        assertFalse(userSecurityRepository.findById("USER0001").isPresent());
    }

    // ========== TransactionType Repository ==========

    @Test
    void transactionTypeRepository_saveAndFind() {
        TransactionType type = new TransactionType();
        type.setTranTypeCd("01");
        type.setTranTypeDesc("Purchase");
        transactionTypeRepository.save(type);

        Optional<TransactionType> found = transactionTypeRepository.findById("01");
        assertTrue(found.isPresent());
        assertEquals("Purchase", found.get().getTranTypeDesc());
    }

    // ========== TransactionCategory Repository ==========

    @Test
    void transactionCategoryRepository_saveAndFind() {
        TransactionCategory cat = new TransactionCategory();
        cat.setTranTypeCd("01");
        cat.setTranCatCd(1);
        cat.setTranCatDesc("Grocery");
        transactionCategoryRepository.save(cat);

        Optional<TransactionCategory> found = transactionCategoryRepository.findById(
                new TransactionCategoryId("01", 1));
        assertTrue(found.isPresent());
        assertEquals("Grocery", found.get().getTranCatDesc());
    }

    @Test
    void transactionCategoryRepository_findByTranTypeCd() {
        TransactionCategory cat1 = new TransactionCategory();
        cat1.setTranTypeCd("01");
        cat1.setTranCatCd(1);
        cat1.setTranCatDesc("Grocery");
        transactionCategoryRepository.save(cat1);

        TransactionCategory cat2 = new TransactionCategory();
        cat2.setTranTypeCd("01");
        cat2.setTranCatCd(2);
        cat2.setTranCatDesc("Gas");
        transactionCategoryRepository.save(cat2);

        List<TransactionCategory> found = transactionCategoryRepository.findByTranTypeCd("01");
        assertEquals(2, found.size());
    }

    // ========== Helper Methods ==========

    private Account createTestAccount(String acctId) {
        Account account = new Account();
        account.setAcctId(acctId);
        account.setActiveStatus("Y");
        account.setCurrentBalance(new BigDecimal("1500.00"));
        account.setCreditLimit(new BigDecimal("5000.00"));
        account.setCashCreditLimit(new BigDecimal("1500.00"));
        account.setOpenDate("2020-01-15");
        account.setExpirationDate("2025-01-15");
        account.setCurrentCycleCredit(BigDecimal.ZERO);
        account.setCurrentCycleDebit(BigDecimal.ZERO);
        account.setGroupId("GROUP01");
        return account;
    }

    private Card createTestCard(String cardNum, String acctId) {
        Card card = new Card();
        card.setCardNum(cardNum);
        card.setCardAcctId(acctId);
        card.setCardCvvCode(123);
        card.setCardEmbossedName("JOHN DOE");
        card.setCardExpirationDate("2025-01-15");
        card.setCardActiveStatus("Y");
        return card;
    }

    private Customer createTestCustomer(String custId) {
        Customer customer = new Customer();
        customer.setCustId(custId);
        customer.setCustFirstName("JOHN");
        customer.setCustMiddleName("M");
        customer.setCustLastName("DOE");
        customer.setCustAddrLine1("123 MAIN ST");
        customer.setCustAddrStateCd("NY");
        customer.setCustAddrCountryCd("US");
        customer.setCustAddrZip("10001");
        customer.setCustPhoneNum1("(212)555-1234");
        customer.setCustSsn("123456789");
        customer.setCustDob("1985-03-15");
        customer.setCustFicoCreditScore(750);
        return customer;
    }

    private Transaction createTestTransaction(String tranId) {
        Transaction tran = new Transaction();
        tran.setTranId(tranId);
        tran.setTranTypeCd("01");
        tran.setTranCatCd(1);
        tran.setTranSource("ONLINE");
        tran.setTranDesc("TEST PURCHASE");
        tran.setTranAmt(new BigDecimal("45.67"));
        tran.setTranCardNum("4111111111111111");
        tran.setTranOrigTs("2024-01-15-10.30.00.000000");
        tran.setTranProcTs("2024-01-15-10.30.05.000000");
        return tran;
    }

    private UserSecurity createTestUser(String userId, String type) {
        UserSecurity user = new UserSecurity();
        user.setUsrId(userId);
        user.setUsrFirstName("FIRST");
        user.setUsrLastName("LAST");
        user.setUsrPassword(userId);
        user.setUsrType(type);
        return user;
    }
}
