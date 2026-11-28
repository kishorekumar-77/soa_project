package com.spendwise.expense.config;

import com.spendwise.expense.entity.Expense;
import com.spendwise.expense.entity.PaymentMethod;
import com.spendwise.expense.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ExpenseRepository expenseRepository;

    @Override
    public void run(String... args) {
        if (expenseRepository.count() == 0) {
            LocalDate today = LocalDate.now();

            List<Expense> sampleExpenses = List.of(
                    Expense.builder().userId(1L).amount(new BigDecimal("1250.50")).description("Grocery Shopping").categoryId(1L).expenseDate(today.minusDays(1)).paymentMethod(PaymentMethod.CREDIT_CARD).merchant("Supermarket Mart").build(),
                    Expense.builder().userId(1L).amount(new BigDecimal("450.00")).description("Uber Ride to Office").categoryId(2L).expenseDate(today.minusDays(2)).paymentMethod(PaymentMethod.UPI).merchant("Uber Tech").build(),
                    Expense.builder().userId(1L).amount(new BigDecimal("3500.00")).description("Monthly Electricity Bill").categoryId(7L).expenseDate(today.minusDays(5)).paymentMethod(PaymentMethod.BANK_TRANSFER).merchant("State Power Board").build(),
                    Expense.builder().userId(1L).amount(new BigDecimal("850.00")).description("Team Lunch").categoryId(1L).expenseDate(today.minusDays(3)).paymentMethod(PaymentMethod.DEBIT_CARD).merchant("Bistro & Cafe").build(),
                    Expense.builder().userId(1L).amount(new BigDecimal("2499.00")).description("Wireless Headphones").categoryId(3L).expenseDate(today.minusDays(8)).paymentMethod(PaymentMethod.CREDIT_CARD).merchant("Electronics Megastore").build(),
                    Expense.builder().userId(1L).amount(new BigDecimal("699.00")).description("Movie Tickets & Popcorn").categoryId(4L).expenseDate(today.minusDays(10)).paymentMethod(PaymentMethod.UPI).merchant("Cineplex Cinemas").build(),
                    Expense.builder().userId(1L).amount(new BigDecimal("1500.00")).description("Routine Dental Checkup").categoryId(5L).expenseDate(today.minusDays(12)).paymentMethod(PaymentMethod.CASH).merchant("City Dental Care").build(),
                    Expense.builder().userId(1L).amount(new BigDecimal("1850.00")).description("Fuel Refill").categoryId(2L).expenseDate(today.minusDays(4)).paymentMethod(PaymentMethod.UPI).merchant("Shell Station").build()
            );

            expenseRepository.saveAll(sampleExpenses);
            log.info("Initialized {} demo expenses for user 1.", sampleExpenses.size());
        }
    }
}
