package info5153.case_study.server.products;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin
@RepositoryRestResource(collectionResourceRel = "products", path = "products")
public interface ProductRepository extends CrudRepository<Product, String> {
    @Modifying
    @Transactional
    @Query("DELETE from Product WHERE id = ?1")
    int deleteOne(String id);

    // all products that belong to a vendor (derived query on the vendorId field)
    List<Product> findByVendorId(long vendorId);
}