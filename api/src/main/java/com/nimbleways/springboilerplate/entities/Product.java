package com.nimbleways.springboilerplate.entities;

import java.time.LocalDate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A product of the catalog. Besides its persisted state, it answers the business questions about
 * its own stock, season and expiry, so that these rules live in a single place.
 */
@Entity
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** Number of days needed to restock the product. */
    @Column(name = "lead_time")
    private Integer leadTime;

    /** Number of units available in stock. */
    @Column(name = "available")
    private Integer available;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private ProductType type;

    @Column(name = "name")
    private String name;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "season_start_date")
    private LocalDate seasonStartDate;

    @Column(name = "season_end_date")
    private LocalDate seasonEndDate;

    public boolean isInStock() {
        return available > 0;
    }

    public boolean hasLeadTime() {
        return leadTime > 0;
    }

    /** Removes one sold unit from the stock. */
    public void decrementAvailable() {
        if (!isInStock()) {
            throw new IllegalStateException("Product " + name + " is out of stock and cannot be decremented");
        }
        available--;
    }

    /** Takes the product off sale by emptying its stock. */
    public void markAsUnavailable() {
        available = 0;
    }

    /** A product is expired from its expiry date onwards. */
    public boolean isExpiredAt(LocalDate date) {
        return !expiryDate.isAfter(date);
    }

    /** The season is open strictly between its start and end dates. */
    public boolean isInSeasonAt(LocalDate date) {
        return date.isAfter(seasonStartDate) && date.isBefore(seasonEndDate);
    }

    public boolean isSeasonNotStartedAt(LocalDate date) {
        return seasonStartDate.isAfter(date);
    }

    /** Whether a restocking ordered on {@code date} would only arrive once the season is over. */
    public boolean isRestockExpectedAfterSeasonEnd(LocalDate date) {
        return date.plusDays(leadTime).isAfter(seasonEndDate);
    }
}
