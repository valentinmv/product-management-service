package com.vmv.products.service;

import com.vmv.products.dto.ProductRequest;
import com.vmv.products.dto.ProductResponse;
import com.vmv.products.entity.Product;
import com.vmv.products.exception.DuplicateSkuException;
import com.vmv.products.mapper.ProductMapper;
import com.vmv.products.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public ProductResponse create(ProductRequest request){
        if (repository.existsBySku(request.sku())){
            throw new DuplicateSkuException(request.sku());
        }

        Product product = mapper.toEntity(request);

        Product saveProduct = repository.save(product);

        return mapper.roResponse(saveProduct);
    }
}
