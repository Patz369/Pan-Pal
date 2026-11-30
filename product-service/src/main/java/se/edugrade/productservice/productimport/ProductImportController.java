package se.edugrade.productservice.productimport;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductImportController {

    private final ProductListImportService productListImportService;

    @PostMapping("/import")
    public ResponseEntity<ImportResponse> importProductList(
            @AuthenticationPrincipal(expression = "subject") String ownerSubject,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(productListImportService.replaceProductList(ownerSubject, file));
    }
}
