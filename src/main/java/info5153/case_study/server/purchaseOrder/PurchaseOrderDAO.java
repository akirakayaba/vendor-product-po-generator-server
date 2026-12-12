package info5153.case_study.server.purchaseOrder;

import info5153.case_study.server.products.Product;
import info5153.case_study.server.products.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class PurchaseOrderDAO {
    @PersistenceContext
    private EntityManager entityManager; // JPA's core interface for interacting with the database — save, find, update

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public PurchaseOrder create(PurchaseOrder report) {

        report.setDate(LocalDateTime.now());
        entityManager.persist(report); // Needed to generate the PO ID

        // For every item in the PO: set the item's FK to the PO's ID, save the item,
        // then update that product's inventory levels
        for (PurchaseOrderLineItem item : report.getItems()) {
            item.setPoId(report.getID()); // set FK
            entityManager.persist(item); // INSERT item

            Optional<Product> nullableProduct = productRepository.findById(item.getProductId());
            if (nullableProduct.isPresent()) {
                Product product = nullableProduct.get();

                // Lower the QOH by the ordered quantity, but never below zero
                if (item.getQuantity() < product.getQoh()) {
                    product.setQoh(product.getQoh() - item.getQuantity());
                } else {
                    product.setQoh(0);
                }

                // Re-order when the QOH reaches the re-order point
                if (product.getQoh() <= product.getRop()) {
                    product.setQoo(product.getQoo() + product.getEoq());
                }

                productRepository.save(product); // UPDATE product
            }
        }

        entityManager.flush();
        entityManager.refresh(report);
        return report;
    }
}
