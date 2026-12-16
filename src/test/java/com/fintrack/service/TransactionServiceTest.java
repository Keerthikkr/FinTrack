package com.fintrack.service;

import com.fintrack.dto.CreateTransactionRequest;
import com.fintrack.dto.TransferRequest;
import com.fintrack.dto.TransferResponse;
import com.fintrack.dto.TransactionResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.Category;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.TransactionType;
import com.fintrack.entity.TransferDirection;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.InsufficientBalanceException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransactionService transactionService;

    private User user;
    private Account account;
    private Category expenseCategory;

    @BeforeEach
    void setUp() {

        user = new User();

        user.setName("Karthik");
        user.setEmail("karthik@example.com");

        account = new Account();

        account.setName("SBI Savings");
        account.setBalance(
                new BigDecimal("50000.00")
        );

        expenseCategory = new Category();

        expenseCategory.setName("Food");
        expenseCategory.setType(
                TransactionType.EXPENSE
        );
    }

    // =========================================================
    // TEST 1
    // CREATE EXPENSE
    // =========================================================

    @Test
    void createExpense_shouldReduceAccountBalance() {

        CreateTransactionRequest request =
                new CreateTransactionRequest();

        request.setAmount(
                new BigDecimal("500.00")
        );

        request.setType(
                TransactionType.EXPENSE
        );

        request.setDescription("Lunch");

        request.setAccountId(1L);
        request.setCategoryId(1L);

        when(userRepository.findByEmail(
                "karthik@example.com"
        )).thenReturn(Optional.of(user));

        when(accountRepository.findByIdAndUserId(
                1L,
                user.getId()
        )).thenReturn(Optional.of(account));

        when(categoryRepository.findByIdAndUserId(
                1L,
                user.getId()
        )).thenReturn(Optional.of(expenseCategory));

        Transaction savedTransaction =
                new Transaction();

        savedTransaction.setAmount(
                new BigDecimal("500.00")
        );

        savedTransaction.setType(
                TransactionType.EXPENSE
        );

        savedTransaction.setDescription(
                "Lunch"
        );

        savedTransaction.setAccount(
                account
        );

        savedTransaction.setCategory(
                expenseCategory
        );

        when(transactionRepository.save(
                any(Transaction.class)
        )).thenReturn(savedTransaction);

        TransactionResponse response =
                transactionService.create(
                        "karthik@example.com",
                        request
                );

        assertNotNull(response);

        assertEquals(
                new BigDecimal("49500.00"),
                account.getBalance()
        );

        assertEquals(
                new BigDecimal("500.00"),
                response.getAmount()
        );

        assertEquals(
                TransactionType.EXPENSE,
                response.getType()
        );

        verify(
                transactionRepository,
                times(1)
        ).save(any(Transaction.class));
    }

    // =========================================================
    // TEST 2
    // CREATE INCOME
    // =========================================================

    @Test
    void createIncome_shouldIncreaseAccountBalance() {

        CreateTransactionRequest request =
                new CreateTransactionRequest();

        request.setAmount(
                new BigDecimal("5000.00")
        );

        request.setType(
                TransactionType.INCOME
        );

        request.setDescription(
                "Freelance payment"
        );

        request.setAccountId(1L);

        when(userRepository.findByEmail(
                "karthik@example.com"
        )).thenReturn(Optional.of(user));

        when(accountRepository.findByIdAndUserId(
                1L,
                user.getId()
        )).thenReturn(Optional.of(account));

        Transaction savedTransaction =
                new Transaction();

        savedTransaction.setAmount(
                new BigDecimal("5000.00")
        );

        savedTransaction.setType(
                TransactionType.INCOME
        );

        savedTransaction.setDescription(
                "Freelance payment"
        );

        savedTransaction.setAccount(
                account
        );

        when(transactionRepository.save(
                any(Transaction.class)
        )).thenReturn(savedTransaction);

        TransactionResponse response =
                transactionService.create(
                        "karthik@example.com",
                        request
                );

        assertNotNull(response);

        assertEquals(
                new BigDecimal("55000.00"),
                account.getBalance()
        );

        assertEquals(
                TransactionType.INCOME,
                response.getType()
        );

        verify(
                transactionRepository,
                times(1)
        ).save(any(Transaction.class));
    }

    // =========================================================
    // TEST 3
    // INSUFFICIENT BALANCE
    // =========================================================

    @Test
    void createExpense_withInsufficientBalance_shouldThrowException() {

        account.setBalance(
                new BigDecimal("1000.00")
        );

        CreateTransactionRequest request =
                new CreateTransactionRequest();

        request.setAmount(
                new BigDecimal("5000.00")
        );

        request.setType(
                TransactionType.EXPENSE
        );

        request.setDescription(
                "Expensive purchase"
        );

        request.setAccountId(1L);
        request.setCategoryId(1L);

        when(userRepository.findByEmail(
                "karthik@example.com"
        )).thenReturn(Optional.of(user));

        when(accountRepository.findByIdAndUserId(
                1L,
                user.getId()
        )).thenReturn(Optional.of(account));

        when(categoryRepository.findByIdAndUserId(
                1L,
                user.getId()
        )).thenReturn(Optional.of(expenseCategory));

        assertThrows(
                InsufficientBalanceException.class,
                () -> transactionService.create(
                        "karthik@example.com",
                        request
                )
        );

        assertEquals(
                new BigDecimal("1000.00"),
                account.getBalance()
        );

        verify(
                transactionRepository,
                never()
        ).save(any(Transaction.class));
    }

    // =========================================================
    // TEST 4
    // WRONG CATEGORY TYPE
    // =========================================================

    @Test
    void createTransaction_withWrongCategoryType_shouldThrowException() {

        Category incomeCategory =
                new Category();

        incomeCategory.setName(
                "Freelance Income"
        );

        incomeCategory.setType(
                TransactionType.INCOME
        );

        CreateTransactionRequest request =
                new CreateTransactionRequest();

        request.setAmount(
                new BigDecimal("500.00")
        );

        request.setType(
                TransactionType.EXPENSE
        );

        request.setDescription(
                "Lunch"
        );

        request.setAccountId(1L);
        request.setCategoryId(2L);

        when(userRepository.findByEmail(
                "karthik@example.com"
        )).thenReturn(Optional.of(user));

        when(accountRepository.findByIdAndUserId(
                1L,
                user.getId()
        )).thenReturn(Optional.of(account));

        when(categoryRepository.findByIdAndUserId(
                2L,
                user.getId()
        )).thenReturn(Optional.of(incomeCategory));

        assertThrows(
                BadRequestException.class,
                () -> transactionService.create(
                        "karthik@example.com",
                        request
                )
        );

        assertEquals(
                new BigDecimal("50000.00"),
                account.getBalance()
        );

        verify(
                transactionRepository,
                never()
        ).save(any(Transaction.class));
    }

    // =========================================================
    // TEST 5
    // SUCCESSFUL TRANSFER
    // =========================================================

    @Test
    void transfer_shouldUpdateBothAccountBalances() {

        Account destination =
                new Account();

        destination.setName(
                "HDFC Savings"
        );

        destination.setBalance(
                new BigDecimal("10000.00")
        );

        TransferRequest request =
                new TransferRequest();

        request.setAmount(
                new BigDecimal("5000.00")
        );

        request.setSourceAccountId(1L);

        request.setDestinationAccountId(2L);

        request.setDescription(
                "Transfer to HDFC"
        );

        when(userRepository.findByEmail(
                "karthik@example.com"
        )).thenReturn(Optional.of(user));

        when(accountRepository.findByIdAndUserId(
                1L,
                user.getId()
        )).thenReturn(Optional.of(account));

        when(accountRepository.findByIdAndUserId(
                2L,
                user.getId()
        )).thenReturn(Optional.of(destination));

        TransferResponse response =
                transactionService.transfer(
                        "karthik@example.com",
                        request
                );

        assertNotNull(response);

        assertEquals(
                new BigDecimal("45000.00"),
                account.getBalance()
        );

        assertEquals(
                new BigDecimal("15000.00"),
                destination.getBalance()
        );

        assertEquals(
                new BigDecimal("5000.00"),
                response.getAmount()
        );

        assertEquals(
                "Transfer successful",
                response.getMessage()
        );

        ArgumentCaptor<Transaction> transactionCaptor =
                ArgumentCaptor.forClass(Transaction.class);

        verify(
                transactionRepository,
                times(2)
        ).save(transactionCaptor.capture());

        var savedTransactions = transactionCaptor.getAllValues();

        assertEquals(2, savedTransactions.size());
        assertEquals(
                TransferDirection.DEBIT,
                savedTransactions.get(0).getTransferDirection()
        );
        assertEquals(
                TransferDirection.CREDIT,
                savedTransactions.get(1).getTransferDirection()
        );
        assertEquals(
                savedTransactions.get(0).getTransferReference(),
                savedTransactions.get(1).getTransferReference()
        );
        assertNotNull(savedTransactions.get(0).getReference());
    }

    // =========================================================
    // TEST 6
    // IDEMPOTENT TRANSFER RETRY
    // =========================================================

    @Test
    void transfer_withSameIdempotencyKey_shouldNotCreateDuplicate() {

        Transaction existing = new Transaction();
        existing.setAmount(new BigDecimal("5000.00"));
        existing.setType(TransactionType.TRANSFER);
        existing.setAccount(account);
        existing.setTransferReference("transfer-123");
        existing.setTransferDirection(TransferDirection.DEBIT);
        existing.setCounterpartyAccountId(2L);
        existing.setIdempotencyKey("checkout-123");

        TransferRequest request = new TransferRequest();
        request.setAmount(new BigDecimal("5000.00"));
        request.setSourceAccountId(1L);
        request.setDestinationAccountId(2L);
        request.setIdempotencyKey("checkout-123");

        when(userRepository.findByEmail("karthik@example.com"))
                .thenReturn(Optional.of(user));
        when(transactionRepository.findByUserIdAndIdempotencyKey(
                user.getId(), "checkout-123"))
                .thenReturn(Optional.of(existing));

        TransferResponse response =
                transactionService.transfer("karthik@example.com", request);

        assertEquals("Transfer already processed", response.getMessage());
        assertEquals("transfer-123", response.getTransferReference());

        verify(transactionRepository, never()).save(any(Transaction.class));
        verify(accountRepository, never()).findByIdAndUserId(
                anyLong(), anyLong());
    }

    // =========================================================
    // TEST 7
    // TRANSFER WITH INSUFFICIENT BALANCE
    // =========================================================

    @Test
    void transfer_withInsufficientBalance_shouldThrowException() {

        account.setBalance(
                new BigDecimal("1000.00")
        );

        Account destination =
                new Account();

        destination.setName(
                "HDFC Savings"
        );

        destination.setBalance(
                new BigDecimal("10000.00")
        );

        TransferRequest request =
                new TransferRequest();

        request.setAmount(
                new BigDecimal("5000.00")
        );

        request.setSourceAccountId(1L);

        request.setDestinationAccountId(2L);

        request.setDescription(
                "Transfer"
        );

        when(userRepository.findByEmail(
                "karthik@example.com"
        )).thenReturn(Optional.of(user));

        when(accountRepository.findByIdAndUserId(
                1L,
                user.getId()
        )).thenReturn(Optional.of(account));

        when(accountRepository.findByIdAndUserId(
                2L,
                user.getId()
        )).thenReturn(Optional.of(destination));

        assertThrows(
                InsufficientBalanceException.class,
                () -> transactionService.transfer(
                        "karthik@example.com",
                        request
                )
        );

        assertEquals(
                new BigDecimal("1000.00"),
                account.getBalance()
        );

        assertEquals(
                new BigDecimal("10000.00"),
                destination.getBalance()
        );

        verify(
                transactionRepository,
                never()
        ).save(any(Transaction.class));
    }

    // =========================================================
    // TEST 8
    // SAME SOURCE AND DESTINATION
    // =========================================================

    @Test
    void transfer_toSameAccount_shouldThrowException() {

        TransferRequest request =
                new TransferRequest();

        request.setAmount(
                new BigDecimal("1000.00")
        );

        request.setSourceAccountId(1L);

        request.setDestinationAccountId(1L);

        request.setDescription(
                "Invalid transfer"
        );

        when(userRepository.findByEmail(
                "karthik@example.com"
        )).thenReturn(Optional.of(user));

        assertThrows(
                BadRequestException.class,
                () -> transactionService.transfer(
                        "karthik@example.com",
                        request
                )
        );

        verify(
                accountRepository,
                never()
        ).findByIdAndUserId(
                anyLong(),
                anyLong()
        );

        verify(
                transactionRepository,
                never()
        ).save(any(Transaction.class));
    }

    // =========================================================
    // TEST 9
    // USER NOT FOUND
    // =========================================================

    @Test
    void createTransaction_withUnknownUser_shouldThrowException() {

        CreateTransactionRequest request =
                new CreateTransactionRequest();

        request.setAmount(
                new BigDecimal("500.00")
        );

        request.setType(
                TransactionType.EXPENSE
        );

        request.setAccountId(1L);

        when(userRepository.findByEmail(
                "unknown@example.com"
        )).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> transactionService.create(
                        "unknown@example.com",
                        request
                )
        );

        verify(
                accountRepository,
                never()
        ).findByIdAndUserId(
                anyLong(),
                anyLong()
        );
    }
}