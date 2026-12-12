package info5153.case_study.server.purchaseOrder;

import info5153.case_study.server.products.Product;
import info5153.case_study.server.products.ProductRepository;
import info5153.case_study.server.vendor.Vendor;
import info5153.case_study.server.vendor.VendorRepository;
import info5153.case_study.server.qr.QRCodeGenerator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.URL;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

// NOTE: no "extends AbstractPdfView" - this project is on Spring Boot 4 (Spring Framework 7), where that
// class no longer exists, and a static helper does not need it anyway.
public class PDFGenerator {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.13"); // same rate as the client's generator

    public static ByteArrayInputStream generatePurchaseOrder(
            String id,
            VendorRepository vendorRepository,
            ProductRepository productRepository,
            PurchaseOrderRepository purchaseOrderRepository) {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {

            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            Locale locale = Locale.of("en", "CA");
            NumberFormat numberFormatter = NumberFormat.getCurrencyInstance(locale);
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            // App Logo
            URL imageUrl = PDFGenerator.class.getResource("/static/images/logo.png");
            Image img = new Image(ImageDataFactory.create(imageUrl)).setMaxHeight(64)
                    .setHorizontalAlignment(HorizontalAlignment.CENTER);
            document.add(img);

            document.add(new Paragraph("Purchase Order ID #" + id).setFont(font).setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER).simulateBold());

            // Table created, but not added yet
            Table table = new Table(5);
            table.setWidth(new UnitValue(UnitValue.PERCENT, 100));

            // Headers
            String[] headers = { "Product ID", "Name", "Quantity", "Unit Cost", "Cost" };
            for (String header : headers) {
                Cell headerCell = new Cell().add(new Paragraph(header).setFont(font).setFontSize(12).simulateBold())
                        .setTextAlignment(TextAlignment.CENTER);
                table.addCell(headerCell);
            }

            // To store the date when the Purchase Order was generated
            String poDate = "";

            // Summary encoded in the QR code: ID, vendor info, total, and date
            String summary = "Purchase Order ID #" + id + "\n";

            // Table Data
            Optional<PurchaseOrder> nullablePO = purchaseOrderRepository.findById(Long.parseLong(id));
            if (nullablePO.isPresent()) {

                PurchaseOrder po = nullablePO.get();
                poDate = dateTimeFormatter.format(po.getDate());

                Optional<Vendor> nullableVendor = vendorRepository.findById(po.getVendorId());
                if (nullableVendor.isPresent()) {

                    // Vendor data
                    Vendor vendor = nullableVendor.get();
                    String vendorInfo = "Vendor: " + vendor.getName() + " (" + vendor.getEmail() + ")";

                    summary += vendorInfo + "\n";

                    document.add(new Paragraph(vendorInfo).setFont(font).setFontSize(12)
                            .setTextAlignment(TextAlignment.CENTER).simulateBold());
                }

                BigDecimal subtotal = BigDecimal.ZERO;

                for (PurchaseOrderLineItem item : po.getItems()) {
                    Optional<Product> nullableProduct = productRepository.findById(item.getProductId());
                    if (!nullableProduct.isPresent()) {
                        continue;
                    }

                    Product product = nullableProduct.get();
                    BigDecimal lineCost = product.getCost().multiply(BigDecimal.valueOf(item.getQuantity()));
                    subtotal = subtotal.add(lineCost);

                    // Rows
                    table.addCell(new Cell().add(new Paragraph(item.getProductId()).setFont(font).setFontSize(12)
                            .setTextAlignment(TextAlignment.CENTER)));

                    table.addCell(new Cell().add(new Paragraph(product.getName()).setFont(font).setFontSize(12)
                            .setTextAlignment(TextAlignment.CENTER)));

                    table.addCell(new Cell().add(new Paragraph("" + item.getQuantity()).setFont(font).setFontSize(12)
                            .setTextAlignment(TextAlignment.CENTER)));

                    table.addCell(new Cell().add(new Paragraph(numberFormatter.format(product.getCost()))
                            .setFont(font).setFontSize(12).setTextAlignment(TextAlignment.RIGHT)));

                    table.addCell(new Cell().add(new Paragraph(numberFormatter.format(lineCost))
                            .setFont(font).setFontSize(12).setTextAlignment(TextAlignment.RIGHT)));
                }

                BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
                BigDecimal total = subtotal.add(tax);

                // Footer rows: Subtotal, Tax, Total
                addTotalRow(table, "Subtotal:", numberFormatter.format(subtotal), font, false);
                addTotalRow(table, "Tax:", numberFormatter.format(tax), font, false);
                addTotalRow(table, "Total:", numberFormatter.format(total), font, true);

                summary += "Total: " + numberFormatter.format(total) + "\n" + poDate;
            }

            document.add(new Paragraph("\n"));
            document.add(table);

            document.add(new Paragraph("\n"));
            document.add(new Paragraph(poDate).setTextAlignment(TextAlignment.CENTER));

            // QR Code with the PO summary
            Image qrCode = new Image(ImageDataFactory.create(QRCodeGenerator.generateQRCode(summary)))
                    .scaleAbsolute(128, 128).setHorizontalAlignment(HorizontalAlignment.CENTER);
            document.add(qrCode);
            document.close();

        } catch (Exception ex) {
            Logger.getLogger(PDFGenerator.class.getName()).log(Level.SEVERE, null, ex);
        }

        return new ByteArrayInputStream(baos.toByteArray());
    }

    private static void addTotalRow(Table table, String label, String value, PdfFont font, boolean highlight) {
        Cell labelCell = new Cell(1, 4).add(new Paragraph(label).setFont(font).setFontSize(12).simulateBold()
                .setTextAlignment(TextAlignment.RIGHT));
        table.addCell(labelCell);

        Paragraph valueParagraph = new Paragraph(value).setFont(font).setFontSize(12).simulateBold()
                .setTextAlignment(TextAlignment.RIGHT);
        if (highlight) {
            valueParagraph.setBackgroundColor(ColorConstants.YELLOW);
        }
        table.addCell(new Cell().add(valueParagraph));
    }
}
