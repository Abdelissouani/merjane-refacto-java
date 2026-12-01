package com.nimbleways.springboilerplate.entities;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.seasonalProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import java.time.LocalDate;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@UnitTest
class ProductTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    @Nested
    class Stock {

        @Test
        void productWithUnitsIsInStock() {
            assertThat(normalProduct("Cable", 1, 0).isInStock()).isTrue();
        }

        @Test
        void productWithoutUnitsIsOutOfStock() {
            assertThat(normalProduct("Cable", 0, 0).isInStock()).isFalse();
        }

        @Test
        void decrementRemovesOneUnit() {
            Product product = normalProduct("Cable", 30, 0);

            product.decrementAvailable();

            assertThat(product.getAvailable()).isEqualTo(29);
        }

        @Test
        void decrementOfAnOutOfStockProductIsRejected() {
            Product product = normalProduct("Cable", 0, 0);

            assertThatThrownBy(product::decrementAvailable).isInstanceOf(IllegalStateException.class);
            assertThat(product.getAvailable()).isZero();
        }

        @Test
        void markAsUnavailableEmptiesTheStock() {
            Product product = normalProduct("Cable", 30, 0);

            product.markAsUnavailable();

            assertThat(product.getAvailable()).isZero();
        }

        @Test
        void hasLeadTimeOnlyWhenRestockingTakesAtLeastOneDay() {
            assertThat(normalProduct("Cable", 0, 1).hasLeadTime()).isTrue();
            assertThat(normalProduct("Cable", 0, 0).hasLeadTime()).isFalse();
        }
    }

    @Nested
    class Expiry {

        @Test
        void productIsNotExpiredBeforeItsExpiryDate() {
            assertThat(expirableProduct("Milk", 1, 0, TODAY.plusDays(1)).isExpiredAt(TODAY)).isFalse();
        }

        @Test
        void productIsExpiredOnItsExpiryDate() {
            assertThat(expirableProduct("Milk", 1, 0, TODAY).isExpiredAt(TODAY)).isTrue();
        }

        @Test
        void productIsExpiredAfterItsExpiryDate() {
            assertThat(expirableProduct("Milk", 1, 0, TODAY.minusDays(1)).isExpiredAt(TODAY)).isTrue();
        }
    }

    @Nested
    class Season {

        private final Product summerFruit =
                seasonalProduct("Watermelon", 1, 10, TODAY.minusDays(5), TODAY.plusDays(20));

        @Test
        void seasonIsOpenStrictlyBetweenItsBounds() {
            assertThat(summerFruit.isInSeasonAt(TODAY)).isTrue();
            assertThat(summerFruit.isInSeasonAt(TODAY.minusDays(5))).isFalse();
            assertThat(summerFruit.isInSeasonAt(TODAY.plusDays(20))).isFalse();
            assertThat(summerFruit.isInSeasonAt(TODAY.minusDays(6))).isFalse();
            assertThat(summerFruit.isInSeasonAt(TODAY.plusDays(21))).isFalse();
        }

        @Test
        void seasonIsNotStartedOnlyBeforeItsStartDate() {
            assertThat(summerFruit.isSeasonNotStartedAt(TODAY.minusDays(6))).isTrue();
            assertThat(summerFruit.isSeasonNotStartedAt(TODAY.minusDays(5))).isFalse();
            assertThat(summerFruit.isSeasonNotStartedAt(TODAY)).isFalse();
        }

        @Test
        void restockIsExpectedAfterSeasonEndOnlyWhenLeadTimeGoesBeyondTheEndDate() {
            assertThat(summerFruit.isRestockExpectedAfterSeasonEnd(TODAY.plusDays(9))).isFalse();
            assertThat(summerFruit.isRestockExpectedAfterSeasonEnd(TODAY.plusDays(10))).isFalse();
            assertThat(summerFruit.isRestockExpectedAfterSeasonEnd(TODAY.plusDays(11))).isTrue();
        }
    }
}
