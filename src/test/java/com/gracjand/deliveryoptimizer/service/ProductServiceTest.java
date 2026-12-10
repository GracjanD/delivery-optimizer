package com.gracjand.deliveryoptimizer.service;

import com.gracjand.deliveryoptimizer.dto.ProductResponse;
import com.gracjand.deliveryoptimizer.entity.Product;
import com.gracjand.deliveryoptimizer.exception.ProductDuplicateException;
import com.gracjand.deliveryoptimizer.exception.ProductNotFoundException;
import com.gracjand.deliveryoptimizer.repository.ProductRepository;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Nested
    class GetAll {

        @Test
        void getAll_whenNoProducts_returnsEmptyList() {
            when(productRepository.findAll()).thenReturn(List.of());

            List<ProductResponse> result = productService.getAll();

            assertThat(result).isEmpty();
        }

        @Test
        void getAll_whenProductsExist_returnsListWithProducts() {

            List<Product> products = List.of(
                    new Product("Chleb krojony", new BigDecimal("6.00")),
                    new Product("Chleb wieloziarnisty", new BigDecimal("7.00")),
                    new Product("Chleb żytni", new BigDecimal("7.00"))
            );
            when(productRepository.findAll()).thenReturn(products);

            List<ProductResponse> result = productService.getAll();

            assertThat(result)
                    .extracting(ProductResponse::name, ProductResponse::price)
                    .containsExactly(
                            tuple("Chleb krojony", new BigDecimal("6.00")),
                            tuple("Chleb wieloziarnisty", new BigDecimal("7.00")),
                            tuple("Chleb żytni", new BigDecimal("7.00")));
        }
    }

    @Nested
    class GetById {

        @Test
        void getById_whenProductExists_returnsProductResponse() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            ProductResponse response = productService.getById(1L);

            assertThat(response.name()).isEqualTo(product.getName());
            assertThat(response.price()).isEqualByComparingTo(product.getPrice());
        }

        @ParameterizedTest
        @ValueSource(longs = {98L, 99L, 100L})
        void getById_whenProductDoesNotExist_throwsProductNotFoundException(long id) {

            when(productRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.getById(id))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining(String.valueOf(id));
        }
    }

    @Nested
    class Create {

        @Test
        void create_whenProductIsWellFormed_returnsProductResponse() {

            String name = "Chleb krojony";
            BigDecimal price = new BigDecimal("6.00");
            when(productRepository.existsByName("Chleb krojony")).thenReturn(false);
            when(productRepository.save(any(Product.class))).thenReturn(new Product(name, price));

            ProductResponse response = productService.create(name, price);

            ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
            verify(productRepository).save(captor.capture());

            assertThat(response.name()).isEqualTo(name);
            assertThat(response.price()).isEqualByComparingTo(price);

            assertThat(captor.getValue().getName()).isEqualTo(name);
            assertThat(captor.getValue().getPrice()).isEqualByComparingTo(price);
        }

        @Test
        void create_whenProductHasDuplicate_throwsProductDuplicateException() {

            when(productRepository.existsByName("Chleb krojony")).thenReturn(true);

            assertThatThrownBy(() -> productService.create("Chleb krojony", new BigDecimal("6.00")))
                    .isInstanceOf(ProductDuplicateException.class);

            verify(productRepository, never()).save(any(Product.class));
        }
    }

    @Nested
    class Update {

        @Test
        void update_whenProductDoesNotExist_throwsProductNotFoundException() {

            when(productRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.update(99L, "Chleb razowy", new BigDecimal("7.00")))
                    .isInstanceOf(ProductNotFoundException.class);
        }

        @Test
        void update_whenNameAlreadyTaken_throwsProductDuplicateException() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(productRepository.existsByNameAndIdNot("Chleb razowy", 1L)).thenReturn(true);

            assertThatThrownBy(() -> productService.update(1L, "Chleb razowy", new BigDecimal("7.00")))
                    .isInstanceOf(ProductDuplicateException.class);
            assertThat(product.getName()).isEqualTo("Chleb krojony");
        }

        @Test
        void update_whenProductExists_updatesNameAndPrice() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            ProductResponse response = productService.update(1L, "Chleb razowy", new BigDecimal("7.00"));

            assertThat(response.name()).isEqualTo("Chleb razowy");
            assertThat(response.price()).isEqualByComparingTo(new BigDecimal("7.00"));

            assertThat(product.getName()).isEqualTo("Chleb razowy");
            assertThat(product.getPrice()).isEqualByComparingTo(new BigDecimal("7.00"));
        }
    }

    @Nested
    class Patch {

        @Test
        void patch_whenProductDoesNotExist_throwsProductNotFoundException() {

            when(productRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.patch(99L, "Chleb krojony", new BigDecimal("6.00")))
                    .isInstanceOf(ProductNotFoundException.class);
        }

        @Test
        void patch_whenNameAlreadyTaken_throwsProductDuplicateException() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(productRepository.existsByNameAndIdNot("Chleb razowy", 1L)).thenReturn(true);

            assertThatThrownBy(() -> productService.patch(1L, "Chleb razowy", new BigDecimal("7.00")))
                    .isInstanceOf(ProductDuplicateException.class);
            assertThat(product.getName()).isEqualTo("Chleb krojony");
        }

        @Test
        void patch_whenNameIsNull_doesNotCheckForDuplicate() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            productService.patch(1L, null, new BigDecimal("7.00"));

            verify(productRepository, never()).existsByNameAndIdNot(any(), any());
        }

        @Test
        void patch_whenProductExists_updatesNameAndPrice() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            ProductResponse response = productService.patch(1L, "Chleb razowy", new BigDecimal("7.00"));

            assertThat(response.name()).isEqualTo("Chleb razowy");
            assertThat(response.price()).isEqualByComparingTo(new BigDecimal("7.00"));

            assertThat(product.getName()).isEqualTo("Chleb razowy");
            assertThat(product.getPrice()).isEqualByComparingTo(new BigDecimal("7.00"));
        }

        @Test
        void patch_whenPriceIsNull_updatesOnlyName() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            ProductResponse response = productService.patch(1L, "Chleb razowy", null);

            assertThat(response.name()).isEqualTo("Chleb razowy");
            assertThat(response.price()).isEqualByComparingTo(product.getPrice());

            assertThat(product.getName()).isEqualTo(response.name());
            assertThat(product.getPrice()).isEqualByComparingTo(new BigDecimal("6.00"));
        }

        @Test
        void patch_whenNameIsNull_updatesOnlyPrice() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            ProductResponse response = productService.patch(1L, null, new BigDecimal("7.00"));

            assertThat(response.name()).isEqualTo(product.getName());
            assertThat(response.price()).isEqualByComparingTo(new BigDecimal("7.00"));

            assertThat(product.getName()).isEqualTo("Chleb krojony");
            assertThat(product.getPrice()).isEqualByComparingTo(response.price());
        }

        @Test
        void patch_whenNameAndPriceAreNull_doesNotUpdateNameAndPrice() {

            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            ProductResponse response = productService.patch(1L, null, null);

            assertThat(response.name()).isEqualTo(product.getName());
            assertThat(response.price()).isEqualByComparingTo(product.getPrice());

            assertThat(product.getName()).isEqualTo("Chleb krojony");
            assertThat(product.getPrice()).isEqualByComparingTo(new BigDecimal("6.00"));
        }
    }

    @Nested
    class DeleteById {

        @Test
        void deleteById_whenProductDoesNotExist_throwsProductNotFoundException() {
            when(productRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.deleteById(99L))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining("99");
            verify(productRepository, never()).delete(any());
        }

        @Test
        void deleteById_whenProductExists_deletesProduct() {
            Product product = aValidProduct();
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            productService.deleteById(1L);

            verify(productRepository).delete(product);
        }
    }

    private Product aValidProduct() {
        return new Product("Chleb krojony", new BigDecimal("6.00"));
    }
}
