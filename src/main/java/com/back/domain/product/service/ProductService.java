package com.back.domain.product.service;

import com.back.domain.product.entity.Product;
import com.back.domain.product.event.EventPublisher;
import com.back.domain.product.event.ProductCreatedEvent;
import com.back.domain.product.event.ProductDeletedEvent;
import com.back.domain.product.event.ProductModifiedEvent;
import com.back.domain.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final EventPublisher eventPublisher;
    private final ProductRepository productRepository;


    public long count() {
        return productRepository.count();
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional
    public Product create(String name, String category, String description, int price) {
        Product product = productRepository.save(new Product(name, category, description, price));

        eventPublisher.publish(new ProductCreatedEvent(
                product.getId().toString(),
                product.getName(),
                product.getDescription(),
                product.getCategory()
        ));

        return product;
    }

    @Transactional
    public void delete(Long id) {
        productRepository.deleteById(id);
        eventPublisher.publish(new ProductDeletedEvent(id.toString()));
    }

    @Transactional
    public int update(Long id, String name, String category, String description, int price) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("product not found: " + id));

        product.update(name, category, description, price);

        eventPublisher.publish(new ProductModifiedEvent(
                product.getId().toString(),
                product.getName(),
                product.getDescription(),
                product.getCategory()
        ));

        return 1;
    }

    public List<Product> search(String keyword) {
        return productRepository.findByNameContaining(keyword);
    }
}
