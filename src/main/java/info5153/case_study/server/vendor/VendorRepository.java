
package info5153.case_study.server.vendor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin 
@RepositoryRestResource(collectionResourceRel = "vendor", path = "vendor")

public interface VendorRepository extends CrudRepository<Vendor, Long>{
    @Modifying
    @Transactional
    @Query("DELETE from Vendor WHERE id = ?1")
    int deleteOne(Long id);
}
