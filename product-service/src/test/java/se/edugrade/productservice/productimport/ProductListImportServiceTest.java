package se.edugrade.productservice.productimport;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.ProductCategory;
import se.edugrade.productservice.product.domain.UnitType;
import se.edugrade.productservice.product.persistence.ProductRepository;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductListImportServiceTest {

    @Mock
    private ProductImportService productImportService;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductListImportService productListImportService;

    @Test
    @DisplayName("En giltig fil ersätter hela avtalslistan")
    void replaceProductList_validFile_replacesProducts() {
        when(productImportService.importProducts(any(InputStream.class)))
                .thenReturn(List.of(createNotfars(), createKyckling()));

        var result = productListImportService.replaceProductList("alice", createFile("innehåll"));

        assertThat(result.getImportedProducts()).isEqualTo(2);
        verify(productRepository).deleteAllByOwnerSubjectInBatch("alice");
        verify(productRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("En ogiltig fil tar inte bort den gamla listan")
    void replaceProductList_invalidFile_keepsOldProducts() {
        when(productImportService.importProducts(any(InputStream.class)))
                .thenThrow(new CsvParsingException("rad 4 (AVT-0003): ogiltigt tal", null));

        assertThatThrownBy(() -> productListImportService.replaceProductList("alice", createFile("innehåll")))
                .isInstanceOf(CsvParsingException.class);

        verify(productRepository, never()).deleteAllByOwnerSubjectInBatch("alice");
        verify(productRepository, never()).saveAll(anyList());
    }

    @Test
    void replaceProductList_invalidNutrition_keepsOldProducts() {
        var importService = new ProductListImportService(new ProductImportService(), productRepository);

        assertThatThrownBy(() -> importService.replaceProductList("alice", createFile(ProductImportServiceTest.csvWithNutrition("{"))))
                .isInstanceOf(CsvParsingException.class).hasMessageContaining("ogiltig JSON");

        verifyNoInteractions(productRepository);
    }

    @Test
    void replaceProductList_duplicateArticleKeepsOldProducts() {
        var importService = new ProductListImportService(new ProductImportService(), productRepository);
        var csv = createFile("""
                Artikelnummer;Benämning;Kategori;Enhet;Total nettomängd;Pris per försäljningsenhet (kr)
                AVT-1;Morot;Färska grönsaker;kg;1;15
                avt-1;Lök;Färska grönsaker;kg;1;18
                """);

        assertThatThrownBy(() -> importService.replaceProductList("alice", csv))
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("rad 3 (avt-1): dubbelt artikelnummer");
        verifyNoInteractions(productRepository);
    }

    @Test
    @DisplayName("En tom fil stoppas innan något läses")
    void replaceProductList_emptyFile_throwsException() {
        assertThatThrownBy(() -> productListImportService.replaceProductList("alice", createFile("")))
                .isInstanceOf(CsvParsingException.class)
                .hasMessage("filen är tom");

        verifyNoInteractions(productImportService, productRepository);
    }

    private MockMultipartFile createFile(String content) {
        return new MockMultipartFile("file", "avtalslista.csv", "text/csv",
                content.getBytes(StandardCharsets.UTF_8));
    }

    private Product createNotfars() {
        return new Product("Nötfärs 10 %, kyld", "AVT-0001", ProductCategory.NOTKOTT,
                UnitType.KILOGRAM, new BigDecimal("10"), new BigDecimal("1040.00"));
    }

    private Product createKyckling() {
        return new Product("Kycklingbröstfilé, kyld", "AVT-0013", ProductCategory.KYCKLING,
                UnitType.KILOGRAM, new BigDecimal("10"), new BigDecimal("920.00"));
    }
}
