package info5153.case_study.server.purchaseOrder;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
public class PurchaseOrderController {
        @Autowired
        private PurchaseOrderDAO reportDAO;

    @PostMapping("/api/po")
    public ResponseEntity<PurchaseOrder> addOne(@RequestBody PurchaseOrder report) {
        return new ResponseEntity<PurchaseOrder>(reportDAO.create(report), HttpStatus.OK);
    }
}
