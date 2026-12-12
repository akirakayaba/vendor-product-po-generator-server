package info5153.case_study.server.purchaseOrder;

import info5153.case_study.server.products.ProductRepository;
import info5153.case_study.server.vendor.VendorRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;

@CrossOrigin
@RestController
public class PurchaseOrderController {
        @Autowired
        private PurchaseOrderDAO reportDAO;

        @Autowired
        private PurchaseOrderRepository purchaseOrderRepository;

        @Autowired
        private VendorRepository vendorRepository;

        @Autowired
        private ProductRepository productRepository;

    @PostMapping("/api/po")
    public ResponseEntity<PurchaseOrder> addOne(@RequestBody PurchaseOrder report) {
        return new ResponseEntity<PurchaseOrder>(reportDAO.create(report), HttpStatus.OK);
    }

    // All purchase orders of one vendor. Matches HttpApiService.getAllByVendorId() on the client:
    // GET /api/po/vendor/{vendorId}
    @GetMapping("/api/po/vendor/{vendorId}")
    public ResponseEntity<Iterable<PurchaseOrder>> findByVendor(@PathVariable long vendorId) {
        return new ResponseEntity<Iterable<PurchaseOrder>>(purchaseOrderRepository.findByVendorId(vendorId), HttpStatus.OK);
    }

    // PDF of one purchase order: GET /api/po/pdf/{id}
    @GetMapping(value = "/api/po/pdf/{id}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<InputStreamResource> purchaseOrderPDF(@PathVariable Long id) {

        ByteArrayInputStream bis = PDFGenerator.generatePurchaseOrder(id.toString(), vendorRepository,
                productRepository, purchaseOrderRepository);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=po_" + id.toString() + ".pdf");

        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }
}
