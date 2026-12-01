package com.nimbleways.springboilerplate.services.implementations.product;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.seasonalProduct;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@UnitTest
@ExtendWith(MockitoExtension.class)
class ProductOrderProcessorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    @Mock
    private ProductOrderHandler normalHandler;

    @Mock
    private ProductOrderHandler seasonalHandler;

    @Mock
    private ProductOrderHandler expirableHandler;

    @Test
    void eachProductIsRoutedToTheHandlerOfItsType() {
        givenSupportedTypes();
        ProductOrderProcessor processor =
                new ProductOrderProcessor(List.of(normalHandler, seasonalHandler, expirableHandler));
        Product normal = normalProduct("USB Cable", 30, 15);
        Product seasonal = seasonalProduct("Watermelon", 30, 15, TODAY.minusDays(2), TODAY.plusDays(58));
        Product expirable = expirableProduct("Butter", 30, 15, TODAY.plusDays(26));

        processor.process(normal);
        processor.process(seasonal);
        processor.process(expirable);

        verify(normalHandler).handle(normal);
        verify(seasonalHandler).handle(seasonal);
        verify(expirableHandler).handle(expirable);
        verify(normalHandler, never()).handle(seasonal);
        verify(seasonalHandler, never()).handle(expirable);
        verify(expirableHandler, never()).handle(normal);
    }

    @Test
    void creationFailsWhenAProductTypeHasNoHandler() {
        when(normalHandler.supportedType()).thenReturn(ProductType.NORMAL);
        when(seasonalHandler.supportedType()).thenReturn(ProductType.SEASONAL);
        List<ProductOrderHandler> handlers = List.of(normalHandler, seasonalHandler);

        assertThatThrownBy(() -> new ProductOrderProcessor(handlers))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("EXPIRABLE");
    }

    @Test
    void creationFailsWhenAProductTypeHasSeveralHandlers() {
        when(normalHandler.supportedType()).thenReturn(ProductType.NORMAL);
        when(seasonalHandler.supportedType()).thenReturn(ProductType.NORMAL);
        List<ProductOrderHandler> handlers = List.of(normalHandler, seasonalHandler, expirableHandler);

        assertThatThrownBy(() -> new ProductOrderProcessor(handlers))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("NORMAL");
    }

    private void givenSupportedTypes() {
        when(normalHandler.supportedType()).thenReturn(ProductType.NORMAL);
        when(seasonalHandler.supportedType()).thenReturn(ProductType.SEASONAL);
        when(expirableHandler.supportedType()).thenReturn(ProductType.EXPIRABLE);
    }
}
