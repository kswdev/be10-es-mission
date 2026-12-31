package com.back.domain.search.listener;

import com.back.domain.product.event.ProductCreatedEvent;
import com.back.domain.product.event.ProductDeletedEvent;
import com.back.domain.product.event.ProductModifiedEvent;
import com.back.domain.search.document.SearchProduct;
import com.back.domain.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class SearchEventListener {

    private final SearchService searchService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void consumeProductCreated(ProductCreatedEvent event) {
        searchService.save(new SearchProduct(
                event.id(),
                event.name(),
                event.name(),
                event.name(),
                event.description(),
                event.category()
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void consumeProductModified(ProductModifiedEvent event) {
        searchService.save(new SearchProduct(
                event.id(),
                event.name(),
                event.name(),
                event.name(),
                event.description(),
                event.category()
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void consumeProductDeleted(ProductDeletedEvent event) {
        searchService.delete(event.id());
    }
}
