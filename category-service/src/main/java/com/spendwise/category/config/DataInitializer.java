package com.spendwise.category.config;

import com.spendwise.category.entity.Budget;
import com.spendwise.category.entity.Category;
import com.spendwise.category.repository.BudgetRepository;
import com.spendwise.category.repository.CategoryRepository;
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

    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            List<Category> defaultCategories = List.of(
                    Category.builder().name("Food").description("Dining out, groceries, snacks & beverages").color("#EF4444").active(true).build(),
                    Category.builder().name("Transport").description("Fuel, taxi, bus, train & flight passes").color("#F59E0B").active(true).build(),
                    Category.builder().name("Shopping").description("Apparel, electronics, home decor & personal items").color("#10B981").active(true).build(),
                    Category.builder().name("Entertainment").description("Movies, concerts, gaming & streaming services").color("#6366F1").active(true).build(),
                    Category.builder().name("Healthcare").description("Medical checkups, pharmacy, gym & wellness").color("#EC4899").active(true).build(),
                    Category.builder().name("Education").description("Books, online courses, tuition & certifications").color("#8B5CF6").active(true).build(),
                    Category.builder().name("Bills").description("Electricity, water, internet, phone & subscriptions").color("#3B82F6").active(true).build(),
                    Category.builder().name("Travel").description("Hotels, vacations & business trips").color("#14B8A6").active(true).build(),
                    Category.builder().name("Utilities").description("Home maintenance, repairs & operational costs").color("#64748B").active(true).build(),
                    Category.builder().name("Other").description("Miscellaneous unclassified expenses").color("#94A3B8").active(true).build()
            );
            categoryRepository.saveAll(defaultCategories);
            log.info("Initialized 10 default expense categories.");
        }

        if (budgetRepository.count() == 0) {
            LocalDate now = LocalDate.now();
            int currentMonth = now.getMonthValue();
            int currentYear = now.getYear();

            Category foodCategory = categoryRepository.findByName("Food").orElse(null);
            Category transportCategory = categoryRepository.findByName("Transport").orElse(null);
            Category shoppingCategory = categoryRepository.findByName("Shopping").orElse(null);
            Category billsCategory = categoryRepository.findByName("Bills").orElse(null);

            if (foodCategory != null) {
                budgetRepository.save(Budget.builder().userId(1L).categoryId(foodCategory.getId()).budgetAmount(new BigDecimal("10000.00")).month(currentMonth).year(currentYear).build());
            }
            if (transportCategory != null) {
                budgetRepository.save(Budget.builder().userId(1L).categoryId(transportCategory.getId()).budgetAmount(new BigDecimal("5000.00")).month(currentMonth).year(currentYear).build());
            }
            if (shoppingCategory != null) {
                budgetRepository.save(Budget.builder().userId(1L).categoryId(shoppingCategory.getId()).budgetAmount(new BigDecimal("8000.00")).month(currentMonth).year(currentYear).build());
            }
            if (billsCategory != null) {
                budgetRepository.save(Budget.builder().userId(1L).categoryId(billsCategory.getId()).budgetAmount(new BigDecimal("6000.00")).month(currentMonth).year(currentYear).build());
            }

            log.info("Initialized sample budgets for default user in current month ({}/{}).", currentMonth, currentYear);
        }
    }
}
