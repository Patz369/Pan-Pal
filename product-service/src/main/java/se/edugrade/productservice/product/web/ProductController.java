package se.edugrade.productservice.product.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import se.edugrade.productservice.product.application.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<ProductResource>> getAll(
            @AuthenticationPrincipal(expression = "subject") String ownerSubject) {
        return ResponseEntity.ok(productService.findAll(ownerSubject));
    }

    @GetMapping(params = "search")
    public ResponseEntity<List<ProductResource>> search(
            @AuthenticationPrincipal(expression = "subject") String ownerSubject,
            @RequestParam(name = "search") String search) {
        return ResponseEntity.ok(productService.search(ownerSubject, search));
    }
}
