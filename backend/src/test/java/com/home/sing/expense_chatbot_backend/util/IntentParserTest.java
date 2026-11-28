package com.home.sing.expense_chatbot_backend.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.YearMonth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.home.sing.expense_chatbot_backend.util.IntentParser.BudgetData;
import com.home.sing.expense_chatbot_backend.util.IntentParser.ExpenseData;
import com.home.sing.expense_chatbot_backend.util.IntentParser.GoalData;
import com.home.sing.expense_chatbot_backend.util.IntentParser.ParsedIntent;

class IntentParserTest {

    @Nested
    @DisplayName("Adding expenses")
    class AddExpense {

        @Test
        void parsesAmountAndCategoryFromPlainLanguage() {
            ParsedIntent result = IntentParser.parseIntent("I spent $50 on lunch");

            assertThat(result.getIntent()).isEqualTo(IntentParser.INTENT_ADD_EXPENSE);
            ExpenseData data = (ExpenseData) result.getData();
            assertThat(data.getAmount()).isEqualByComparingTo("50");
            assertThat(data.getCategory()).isEqualTo("Food");
            assertThat(data.getExpenseDate()).isNotNull();
        }

        @Test
        void parsesDecimalAmountWithoutCurrencySymbol() {
            ParsedIntent result = IntentParser.parseIntent("Paid 12.50 for taxi");

            assertThat(result.getIntent()).isEqualTo(IntentParser.INTENT_ADD_EXPENSE);
            ExpenseData data = (ExpenseData) result.getData();
            assertThat(data.getAmount()).isEqualByComparingTo("12.50");
            assertThat(data.getCategory()).isEqualTo("Transportation");
        }

        @Test
        void fallsBackToOtherWhenNoCategoryKeywordMatches() {
            ParsedIntent result = IntentParser.parseIntent("I spent 30 on a gift");

            ExpenseData data = (ExpenseData) result.getData();
            assertThat(data.getCategory()).isEqualTo("Other");
        }

        @Test
        void treatsExpenseWithoutAmountAsGeneralMessage() {
            ParsedIntent result = IntentParser.parseIntent("I spent too much on lunch");

            assertThat(result.getIntent()).isEqualTo(IntentParser.INTENT_GENERAL);
        }
    }

    @Nested
    @DisplayName("Setting budgets")
    class SetBudget {

        @Test
        void parsesBudgetAmountCategoryAndCurrentMonth() {
            ParsedIntent result = IntentParser.parseIntent("Set food budget to $500");

            assertThat(result.getIntent()).isEqualTo(IntentParser.INTENT_SET_BUDGET);
            BudgetData data = (BudgetData) result.getData();
            assertThat(data.getAmount()).isEqualByComparingTo("500");
            assertThat(data.getCategory()).isEqualTo("Food");
            assertThat(data.getPeriod()).isEqualTo(YearMonth.now().toString());
        }
    }

    @Nested
    @DisplayName("Savings goals")
    class UpdateGoal {

        @Test
        void detectsSavingsAndAmount() {
            ParsedIntent result = IntentParser.parseIntent("I saved $200 towards japan trip");

            assertThat(result.getIntent()).isEqualTo(IntentParser.INTENT_UPDATE_GOAL);
            GoalData data = (GoalData) result.getData();
            assertThat(data.getAmount()).isEqualByComparingTo("200");
        }
    }

    @Nested
    @DisplayName("Queries and other messages")
    class Queries {

        @Test
        void detectsExpenseQuery() {
            assertThat(IntentParser.parseIntent("How much did I spend this month?").getIntent())
                    .isEqualTo(IntentParser.INTENT_QUERY_EXPENSES);
        }

        @Test
        void detectsBudgetQuery() {
            assertThat(IntentParser.parseIntent("What is my budget?").getIntent())
                    .isEqualTo(IntentParser.INTENT_QUERY_BUDGET);
        }

        @Test
        void treatsGreetingAsGeneral() {
            assertThat(IntentParser.parseIntent("Hello").getIntent())
                    .isEqualTo(IntentParser.INTENT_GENERAL);
        }

        @Test
        void treatsNullAndBlankAsGeneralWithNoData() {
            ParsedIntent fromNull = IntentParser.parseIntent(null);
            ParsedIntent fromBlank = IntentParser.parseIntent("   ");

            assertThat(fromNull.getIntent()).isEqualTo(IntentParser.INTENT_GENERAL);
            assertThat(fromNull.getData()).isNull();
            assertThat(fromBlank.getIntent()).isEqualTo(IntentParser.INTENT_GENERAL);
            assertThat(fromBlank.getData()).isNull();
        }
    }

    @Nested
    @DisplayName("Helpers")
    class Helpers {

        @Test
        void extractAmountReturnsNullWhenNoNumber() {
            assertThat(IntentParser.extractAmount("no numbers here")).isNull();
            assertThat(IntentParser.extractAmount(null)).isNull();
        }

        @Test
        void extractAmountReadsFirstNumber() {
            assertThat(IntentParser.extractAmount("$75.25 at the cafe")).isEqualByComparingTo(new BigDecimal("75.25"));
        }

        @Test
        void suggestCategoryMatchesKeywordsCaseInsensitively() {
            assertThat(IntentParser.suggestCategory("Electricity BILL")).isEqualTo("Utilities");
            assertThat(IntentParser.suggestCategory("Doctor visit")).isEqualTo("Health");
            assertThat(IntentParser.suggestCategory("something random")).isNull();
        }
    }
}
