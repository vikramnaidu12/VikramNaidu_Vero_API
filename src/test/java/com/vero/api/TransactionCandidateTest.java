package com.vero.api;

/**
 * TransactionCandidateTest.java
 *
 * This is your file. Write your tests here.
 *
 * The existing test coverage in this project is incomplete. Your job is to
 * add meaningful tests that verify the behaviour of the code you have written
 * or fixed.
 *
 * What that means:
 *   - Tests should validate real behaviour, not just assert that methods exist.
 *   - Consider testing at the controller level (MockMvc) as well as the service level.
 *   - Think about edge cases: what happens with an empty transaction list?
 *     What happens when a month has no transactions?
 *   - Tests must compile and pass cleanly when you submit.
 *
 * What good looks like:
 *   A test that would catch a regression if someone changed the logic you wrote.
 *   Not a test that exists to satisfy a requirement.
 *
 * AI tools are permitted and expected. Document how you used them in DECISIONS.md,
 * including what the tool got wrong or what you changed.
 */

import com.vero.api.model.Category;
import com.vero.api.model.Transaction;
import com.vero.api.util.BudgetCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransactionCandidateTest {

    @Test
    void emptyTransactionList_returnsEmptyMap() {
        Map<Category, BigDecimal> result =
                BudgetCalculator.getTopSpendingCategories(List.of(), 3);

        assertTrue(result.isEmpty());
    }

    @Test
    void topNZero_returnsEmptyMap() {
        Transaction transaction = Transaction.builder()
                .category(Category.FOOD)
                .amount(new BigDecimal("100"))
                .transactionDate(LocalDate.now())
                .build();

        Map<Category, BigDecimal> result =
                BudgetCalculator.getTopSpendingCategories(
                        List.of(transaction), 0);

        assertTrue(result.isEmpty());
    }

    @Test
    void sameCategoryTransactions_areSummedCorrectly() {

        Transaction t1 = Transaction.builder()
                .category(Category.FOOD)
                .amount(new BigDecimal("100"))
                .transactionDate(LocalDate.now())
                .build();

        Transaction t2 = Transaction.builder()
                .category(Category.FOOD)
                .amount(new BigDecimal("50"))
                .transactionDate(LocalDate.now())
                .build();

        Map<Category, BigDecimal> result =
                BudgetCalculator.getTopSpendingCategories(
                        List.of(t1, t2), 5);

        assertEquals(
                new BigDecimal("150"),
                result.get(Category.FOOD)
        );
    }
}