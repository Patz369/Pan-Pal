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
import se.edugrade.productservice.productlist.application.ProductListService;
import se.edugrade.productservice.productlist.persistence.ProductListRepository;
import se.edugrade.productservice.productlist.web.ProductListDetails;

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
class ProductListServiceTest {

    private static final ProductListDetails DETAILS = new ProductListDetails("Gården", "Kött");

    @Mock
    private ProductImportService productImportService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductListRepository productListRepository;

    @InjectMocks
    private ProductListService productListService;

    @Test
    @DisplayName("En giltig fil sparar en ny avtalslista")
    void addList_validFile_savesProducts() {
        when(productImportService.importProducts(any(InputStream.class)))
                .thenReturn(List.of(createNotfars(), createKyckling()));

        var result = productListService.addList("alice", createFile("innehåll"), DETAILS);

        assertThat(result.rowCount()).isEqualTo(2);
        verify(productListRepository).save(any());
        verify(productRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("En ogiltig fil sparar inga produkter eller listor")
    void addList_invalidFile_doesNotWrite() {
        when(productImportService.importProducts(any(InputStream.class)))
                .thenThrow(new CsvParsingException("rad 4 (AVT-0003): ogiltigt tal", null));

        assertThatThrownBy(() -> productListService.addList("alice", createFile("innehåll"), DETAILS))
                .isInstanceOf(CsvParsingException.class);

        verifyNoInteractions(productRepository, productListRepository);
    }

    @Test
    void addList_invalidNutrition_doesNotWrite() {
        var importService = new ProductListService(new ProductImportService(), productRepository, productListRepository);

        var file = createFile(ProductImportServiceTest.csvWithNutrition("{"));
        assertThatThrownBy(() -> importService.addList("alice", file, DETAILS))
                .isInstanceOf(CsvParsingException.class).hasMessageContaining("ogiltig JSON");

        verifyNoInteractions(productRepository);
    }

    @Test
    void addList_duplicateArticle_doesNotWrite() {
        var importService = new ProductListService(new ProductImportService(), productRepository, productListRepository);
        var csv = createFile("""
                Artikelnummer;Benämning;Kategori;Enhet;Total nettomängd;Pris per försäljningsenhet (kr)
                AVT-1;Morot;Färska grönsaker;kg;1;15
                avt-1;Lök;Färska grönsaker;kg;1;18
                """);

        assertThatThrownBy(() -> importService.addList("alice", csv, DETAILS))
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("rad 3 (avt-1): dubbelt artikelnummer");
        verifyNoInteractions(productRepository);
    }

    @Test
    @DisplayName("En tom fil stoppas innan något läses")
    void addList_emptyFile_throwsException() {
        assertThatThrownBy(() -> productListService.addList("alice", createFile(""), DETAILS))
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
