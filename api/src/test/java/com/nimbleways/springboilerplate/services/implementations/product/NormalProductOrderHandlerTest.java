package com.nimbleways.springboilerplate.services.implementations.product;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@UnitTest
@ExtendWith(MockitoExtension.class)
class NormalProductOrderHandlerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private NormalProductOrderHandler handler;

    @Test
    void supportsNormalProducts() {
        assertThat(handler.supportedType()).isEqualTo(ProductType.NORMAL);
    }

    @Test
    void inStockProductIsSold() {
        Product product = normalProduct("USB Cable", 30, 15);

        handler.handle(product);

        verify(productService).sell(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void outOfStockProductWithLeadTimeTriggersADelayNotification() {
        Product product = normalProduct("USB Dongle", 0, 10);

        handler.handle(product);

        verify(productService).notifyDelay(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void outOfStockProductWithoutLeadTimeIsLeftUntouched() {
        Product product = normalProduct("Discontinued Mouse", 0, 0);

        handler.handle(product);

        verifyNoInteractions(productService);
    }
}
