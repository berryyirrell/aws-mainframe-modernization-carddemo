package com.cardemo.config;

import com.cardemo.model.Account;
import com.cardemo.model.Card;
import com.cardemo.model.CardXref;
import com.cardemo.model.Customer;
import com.cardemo.model.Transaction;
import com.cardemo.model.TransactionCategory;
import com.cardemo.model.TransactionType;
import com.cardemo.model.UserSecurity;
import com.cardemo.repository.AccountRepository;
import com.cardemo.repository.CardRepository;
import com.cardemo.repository.CardXrefRepository;
import com.cardemo.repository.CustomerRepository;
import com.cardemo.repository.TransactionCategoryRepository;
import com.cardemo.repository.TransactionRepository;
import com.cardemo.repository.TransactionTypeRepository;
import com.cardemo.repository.UserSecurityRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Data initializer that loads sample data matching COBOL CardDemo data files.
 * Maps to VSAM file data: ACCTDATA, CARDDATA, CUSTDATA, USRSEC, etc.
 * Only active for non-test profiles to avoid interfering with test data.
 */
@Configuration
public class DataInitializer {

    @Bean
    @Profile("!test")
    public CommandLineRunner initData(AccountRepository accountRepo,
                                      CardRepository cardRepo,
                                      CardXrefRepository cardXrefRepo,
                                      CustomerRepository customerRepo,
                                      TransactionRepository transactionRepo,
                                      TransactionTypeRepository tranTypeRepo,
                                      TransactionCategoryRepository tranCatRepo,
                                      UserSecurityRepository userRepo) {
        return args -> {
            // Initialize transaction types - from TRNTYPE data file
            if (tranTypeRepo.count() == 0) {
                TransactionType purchase = new TransactionType();
                purchase.setTranTypeCd("01");
                purchase.setTranTypeDesc("Purchase");
                tranTypeRepo.save(purchase);

                TransactionType returnType = new TransactionType();
                returnType.setTranTypeCd("02");
                returnType.setTranTypeDesc("Return");
                tranTypeRepo.save(returnType);

                TransactionType cashAdvance = new TransactionType();
                cashAdvance.setTranTypeCd("03");
                cashAdvance.setTranTypeDesc("Cash Advance");
                tranTypeRepo.save(cashAdvance);

                TransactionType payment = new TransactionType();
                payment.setTranTypeCd("04");
                payment.setTranTypeDesc("Payment");
                tranTypeRepo.save(payment);

                TransactionType balanceTransfer = new TransactionType();
                balanceTransfer.setTranTypeCd("05");
                balanceTransfer.setTranTypeDesc("Balance Transfer");
                tranTypeRepo.save(balanceTransfer);
            }

            // Initialize transaction categories
            if (tranCatRepo.count() == 0) {
                String[][] categories = {
                        {"01", "0001", "Grocery"},
                        {"01", "0002", "Gas"},
                        {"01", "0003", "Dining"},
                        {"01", "0004", "Travel"},
                        {"01", "0005", "Entertainment"},
                        {"02", "0001", "Merchandise Return"},
                        {"03", "0001", "ATM Withdrawal"},
                        {"04", "0001", "Online Payment"},
                        {"05", "0001", "Balance Transfer In"}
                };
                for (String[] cat : categories) {
                    TransactionCategory tc = new TransactionCategory();
                    tc.setTranTypeCd(cat[0]);
                    tc.setTranCatCd(Integer.parseInt(cat[1]));
                    tc.setTranCatDesc(cat[2]);
                    tranCatRepo.save(tc);
                }
            }

            // Initialize users - from USRSEC data file
            if (userRepo.count() == 0) {
                UserSecurity admin = new UserSecurity();
                admin.setUsrId("ADMIN001");
                admin.setUsrFirstName("ADMIN");
                admin.setUsrLastName("USER");
                admin.setUsrPassword("ADMIN001");
                admin.setUsrType("A");
                userRepo.save(admin);

                UserSecurity user1 = new UserSecurity();
                user1.setUsrId("USER0001");
                user1.setUsrFirstName("FIRST");
                user1.setUsrLastName("USER");
                user1.setUsrPassword("USER0001");
                user1.setUsrType("U");
                userRepo.save(user1);
            }

            // Initialize sample accounts - from ACCTDATA data file
            if (accountRepo.count() == 0) {
                Account acct1 = new Account();
                acct1.setAcctId("00000000001");
                acct1.setActiveStatus("Y");
                acct1.setCurrentBalance(new BigDecimal("1500.00"));
                acct1.setCreditLimit(new BigDecimal("5000.00"));
                acct1.setCashCreditLimit(new BigDecimal("1500.00"));
                acct1.setOpenDate("2020-01-15");
                acct1.setExpirationDate("2025-01-15");
                acct1.setReissueDate("2024-01-15");
                acct1.setCurrentCycleCredit(BigDecimal.ZERO);
                acct1.setCurrentCycleDebit(BigDecimal.ZERO);
                acct1.setAddressZip("10001");
                acct1.setGroupId("GROUP01");
                accountRepo.save(acct1);

                Account acct2 = new Account();
                acct2.setAcctId("00000000002");
                acct2.setActiveStatus("Y");
                acct2.setCurrentBalance(new BigDecimal("2500.50"));
                acct2.setCreditLimit(new BigDecimal("10000.00"));
                acct2.setCashCreditLimit(new BigDecimal("3000.00"));
                acct2.setOpenDate("2019-06-20");
                acct2.setExpirationDate("2025-06-20");
                acct2.setReissueDate("2024-06-20");
                acct2.setCurrentCycleCredit(BigDecimal.ZERO);
                acct2.setCurrentCycleDebit(BigDecimal.ZERO);
                acct2.setAddressZip("20002");
                acct2.setGroupId("GROUP01");
                accountRepo.save(acct2);
            }

            // Initialize sample customers - from CUSTDATA data file
            if (customerRepo.count() == 0) {
                Customer cust1 = new Customer();
                cust1.setCustId("000000001");
                cust1.setCustFirstName("JOHN");
                cust1.setCustMiddleName("M");
                cust1.setCustLastName("DOE");
                cust1.setCustAddrLine1("123 MAIN ST");
                cust1.setCustAddrLine2("APT 4B");
                cust1.setCustAddrStateCd("NY");
                cust1.setCustAddrCountryCd("US");
                cust1.setCustAddrZip("10001");
                cust1.setCustPhoneNum1("(212)555-1234");
                cust1.setCustSsn("123456789");
                cust1.setCustDob("1985-03-15");
                cust1.setCustFicoCreditScore(750);
                customerRepo.save(cust1);

                Customer cust2 = new Customer();
                cust2.setCustId("000000002");
                cust2.setCustFirstName("JANE");
                cust2.setCustMiddleName("A");
                cust2.setCustLastName("SMITH");
                cust2.setCustAddrLine1("456 OAK AVE");
                cust2.setCustAddrStateCd("CA");
                cust2.setCustAddrCountryCd("US");
                cust2.setCustAddrZip("90001");
                cust2.setCustPhoneNum1("(310)555-5678");
                cust2.setCustSsn("987654321");
                cust2.setCustDob("1990-07-22");
                cust2.setCustFicoCreditScore(680);
                customerRepo.save(cust2);
            }

            // Initialize sample cards - from CARDDATA data file
            if (cardRepo.count() == 0) {
                Card card1 = new Card();
                card1.setCardNum("4111111111111111");
                card1.setCardAcctId("00000000001");
                card1.setCardCvvCode(123);
                card1.setCardEmbossedName("JOHN M DOE");
                card1.setCardExpirationDate("2025-01-15");
                card1.setCardActiveStatus("Y");
                cardRepo.save(card1);

                Card card2 = new Card();
                card2.setCardNum("4222222222222222");
                card2.setCardAcctId("00000000002");
                card2.setCardCvvCode(456);
                card2.setCardEmbossedName("JANE A SMITH");
                card2.setCardExpirationDate("2025-06-20");
                card2.setCardActiveStatus("Y");
                cardRepo.save(card2);
            }

            // Initialize cross-references - from CARDXREF data file
            if (cardXrefRepo.count() == 0) {
                CardXref xref1 = new CardXref();
                xref1.setXrefCardNum("4111111111111111");
                xref1.setXrefCustId("000000001");
                xref1.setXrefAcctId("00000000001");
                cardXrefRepo.save(xref1);

                CardXref xref2 = new CardXref();
                xref2.setXrefCardNum("4222222222222222");
                xref2.setXrefCustId("000000002");
                xref2.setXrefAcctId("00000000002");
                cardXrefRepo.save(xref2);
            }

            // Initialize sample transactions - from TRANSACT data file
            if (transactionRepo.count() == 0) {
                Transaction tran1 = new Transaction();
                tran1.setTranId("0000000000000001");
                tran1.setTranTypeCd("01");
                tran1.setTranCatCd(1);
                tran1.setTranSource("ONLINE");
                tran1.setTranDesc("GROCERY PURCHASE");
                tran1.setTranAmt(new BigDecimal("45.67"));
                tran1.setTranCardNum("4111111111111111");
                tran1.setTranMerchantId(100001L);
                tran1.setTranMerchantName("SUPERMART");
                tran1.setTranMerchantCity("NEW YORK");
                tran1.setTranMerchantZip("10001");
                tran1.setTranOrigTs("2024-01-15-10.30.00.000000");
                tran1.setTranProcTs("2024-01-15-10.30.05.000000");
                transactionRepo.save(tran1);
            }
        };
    }
}
