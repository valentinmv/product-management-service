package com.vmv.products.mapper;

import com.vmv.products.dto.ProductRequest;
import com.vmv.products.dto.ProductResponse;
import com.vmv.products.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request){
        return new Product(
                request.sku(),
                request.name(),
                request.description(),
                request.price()
        );
    }

    public ProductResponse roResponse(Product product){
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
