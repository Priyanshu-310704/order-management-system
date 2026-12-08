package com.prysh.order_service.client;

import com.prysh.order_service.dto.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class ProductClient {
    private final RestClient productRestClient;

    public ProductResponse getProductById(Long productId){
        return productRestClient.get()
                .uri("/api/products/{id}",productId)
                .retrieve()
                .body(ProductResponse.class);
    }
}
