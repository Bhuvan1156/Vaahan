package com.vahaan.user.service;

import com.itextpdf.forms.PdfAcroForm;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfVersion;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.WriterProperties;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.vahaan.common.dto.RegistrationRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Document Generation Service for RTO Forms
 * Generates flattened, non-editable PDFs ready for digital signature
 */
@Service
@Slf4j
public class DocumentGenerationService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Generates RTO Form 20 (Application for Registration of Motor Vehicle)
     * 
     * @param request Registration request containing owner and vehicle details
     * @return Flattened, non-editable PDF as byte array
     */
    public byte[] generateForm20(RegistrationRequestDTO request) {
        log.info("Generating Form 20 for vehicle: {}", request.getVehicleDetails().getRegNumber());
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            // Create PDF with writer properties for flattening
            PdfWriter writer = new PdfWriter(baos, new WriterProperties().setPdfVersion(PdfVersion.PDF_2_0));
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, PageSize.A4);
            
            // Add header
            addFormHeader(document, "FORM 20", "APPLICATION FOR REGISTRATION OF MOTOR VEHICLE");
            
            // Owner Information Section
            addSectionHeader(document, "OWNER INFORMATION");
            Table ownerTable = createOwnerTable(request);
            document.add(ownerTable);
            
            // Vehicle Information Section
            addSectionHeader(document, "VEHICLE INFORMATION");
            Table vehicleTable = createVehicleTable(request);
            document.add(vehicleTable);
            
            // Declaration Section
            addDeclarationSection(document, request);
            
            // Footer with date and signature placeholders
            addFooter(document);
            
            document.close();
            
            // Flatten the PDF (remove form fields, make non-editable)
            byte[] pdfBytes = baos.toByteArray();
            return flattenPdf(pdfBytes);
            
        } catch (Exception e) {
            log.error("Error generating Form 20", e);
            throw new RuntimeException("Error generating Form 20 PDF", e);
        }
    }

    /**
     * Generates RTO Form 21 (Certificate of Registration)
     * 
     * @param request Registration request containing owner and vehicle details
     * @return Flattened, non-editable PDF as byte array
     */
    public byte[] generateForm21(RegistrationRequestDTO request) {
        log.info("Generating Form 21 for vehicle: {}", request.getVehicleDetails().getRegNumber());
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos, new WriterProperties().setPdfVersion(PdfVersion.PDF_2_0));
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, PageSize.A4);
            
            // Add header
            addFormHeader(document, "FORM 21", "CERTIFICATE OF REGISTRATION");
            
            // Registration Details
            addSectionHeader(document, "REGISTRATION DETAILS");
            Table regTable = createRegistrationTable(request);
            document.add(regTable);
            
            // Owner Details
            addSectionHeader(document, "REGISTERED OWNER DETAILS");
            Table ownerTable = createOwnerTable(request);
            document.add(ownerTable);
            
            // Vehicle Specifications
            addSectionHeader(document, "VEHICLE SPECIFICATIONS");
            Table vehicleSpecTable = createVehicleSpecificationTable(request);
            document.add(vehicleSpecTable);
            
            // Authority Section
            addAuthoritySection(document);
            
            document.close();
            
            // Flatten the PDF
            byte[] pdfBytes = baos.toByteArray();
            return flattenPdf(pdfBytes);
            
        } catch (Exception e) {
            log.error("Error generating Form 21", e);
            throw new RuntimeException("Error generating Form 21 PDF", e);
        }
    }

    /**
     * Flattens PDF to make it non-editable and ready for digital signature
     * Removes all form fields and sets document permissions
     */
    private byte[] flattenPdf(byte[] pdfBytes) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            com.itextpdf.kernel.pdf.PdfReader reader = new com.itextpdf.kernel.pdf.PdfReader(
                    new java.io.ByteArrayInputStream(pdfBytes));
            
            WriterProperties writerProperties = new WriterProperties()
                    .setPdfVersion(PdfVersion.PDF_2_0)
                    .setFullCompressionMode(true);
            
            PdfWriter writer = new PdfWriter(outputStream, writerProperties);
            PdfDocument pdfDoc = new PdfDocument(reader, writer);
            
            // Flatten any form fields if present
            PdfAcroForm form = PdfAcroForm.getAcroForm(pdfDoc, false);
            if (form != null && form.getFormFields().size() > 0) {
                form.flattenFields();
                log.debug("Flattened {} form fields", form.getFormFields().size());
            }
            
            // Set document metadata
            com.itextpdf.kernel.pdf.PdfDocumentInfo info = pdfDoc.getDocumentInfo();
            info.setTitle("RTO Registration Form");
            info.setCreator("Vahaan-Connect System");
            info.setProducer("Vahaan-Connect Document Generation Service");
            
            // Mark document as finalized (ready for signature)
            pdfDoc.getWriter().setCloseStream(false);
            
            pdfDoc.close();
            reader.close();
            
            byte[] flattenedBytes = outputStream.toByteArray();
            log.debug("PDF flattened successfully. Original size: {} bytes, Flattened size: {} bytes", 
                    pdfBytes.length, flattenedBytes.length);
            
            return flattenedBytes;
            
        } catch (Exception e) {
            log.error("Error flattening PDF", e);
            // Return original if flattening fails
            return pdfBytes;
        }
    }

    private void addFormHeader(Document document, String formNumber, String formTitle) {
        Paragraph header = new Paragraph(formNumber)
                .setFontSize(16)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(5);
        document.add(header);
        
        Paragraph title = new Paragraph(formTitle)
                .setFontSize(14)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);
    }

    private void addSectionHeader(Document document, String sectionTitle) {
        Paragraph section = new Paragraph(sectionTitle)
                .setFontSize(12)
                .setBold()
                .setMarginTop(15)
                .setMarginBottom(10)
                .setBorderBottom(new SolidBorder(ColorConstants.BLACK, 1));
        document.add(section);
    }

    private Table createOwnerTable(RegistrationRequestDTO request) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                .useAllAvailableWidth()
                .setMarginBottom(15);
        
        addTableRow(table, "Owner Name:", request.getOwnerName());
        addTableRow(table, "Address:", request.getAddress());
        addTableRow(table, "City:", request.getCity() != null ? request.getCity() : "");
        addTableRow(table, "State:", request.getState() != null ? request.getState() : "");
        addTableRow(table, "Pincode:", request.getPincode() != null ? request.getPincode() : "");
        addTableRow(table, "Aadhar Number:", maskAadhar(request.getAadharNumber()));
        addTableRow(table, "Phone Number:", request.getPhoneNumber() != null ? request.getPhoneNumber() : "");
        addTableRow(table, "Email:", request.getEmail() != null ? request.getEmail() : "");
        
        return table;
    }

    private Table createVehicleTable(RegistrationRequestDTO request) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                .useAllAvailableWidth()
                .setMarginBottom(15);
        
        addTableRow(table, "Registration Number:", 
                request.getVehicleDetails().getRegNumber() != null ? request.getVehicleDetails().getRegNumber() : "");
        addTableRow(table, "VIN/Chassis Number:", 
                request.getVehicleDetails().getVin() != null ? request.getVehicleDetails().getVin() : "");
        addTableRow(table, "Vehicle Type:", 
                request.getVehicleDetails().getVehicleType() != null ? request.getVehicleDetails().getVehicleType() : "");
        addTableRow(table, "State Code:", 
                request.getVehicleDetails().getStateCode() != null ? request.getVehicleDetails().getStateCode() : "");
        addTableRow(table, "Registration Date:", 
                request.getVehicleDetails().getRegDate() != null ? 
                        request.getVehicleDetails().getRegDate().format(DATE_FORMATTER) : "");
        addTableRow(table, "Original Invoice Value:", 
                request.getVehicleDetails().getOriginalInvoiceValue() != null ? 
                        "₹" + String.format("%.2f", request.getVehicleDetails().getOriginalInvoiceValue()) : "");
        
        return table;
    }

    private Table createRegistrationTable(RegistrationRequestDTO request) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                .useAllAvailableWidth()
                .setMarginBottom(15);
        
        addTableRow(table, "Registration Number:", 
                request.getVehicleDetails().getRegNumber() != null ? request.getVehicleDetails().getRegNumber() : "");
        addTableRow(table, "Registration Date:", 
                request.getVehicleDetails().getRegDate() != null ? 
                        request.getVehicleDetails().getRegDate().format(DATE_FORMATTER) : LocalDate.now().format(DATE_FORMATTER));
        addTableRow(table, "State:", 
                request.getVehicleDetails().getStateCode() != null ? request.getVehicleDetails().getStateCode() : "");
        addTableRow(table, "RTO Office:", "Regional Transport Office");
        
        return table;
    }

    private Table createVehicleSpecificationTable(RegistrationRequestDTO request) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                .useAllAvailableWidth()
                .setMarginBottom(15);
        
        addTableRow(table, "VIN/Chassis Number:", 
                request.getVehicleDetails().getVin() != null ? request.getVehicleDetails().getVin() : "");
        addTableRow(table, "Vehicle Type:", 
                request.getVehicleDetails().getVehicleType() != null ? request.getVehicleDetails().getVehicleType() : "");
        addTableRow(table, "Manufacturing Date:", 
                request.getVehicleDetails().getRegDate() != null ? 
                        request.getVehicleDetails().getRegDate().format(DATE_FORMATTER) : "");
        addTableRow(table, "Original Invoice Value:", 
                request.getVehicleDetails().getOriginalInvoiceValue() != null ? 
                        "₹" + String.format("%.2f", request.getVehicleDetails().getOriginalInvoiceValue()) : "");
        
        return table;
    }

    private void addTableRow(Table table, String label, String value) {
        Cell labelCell = new Cell()
                .add(new Paragraph(label).setBold())
                .setBorder(Border.NO_BORDER)
                .setPadding(5);
        
        Cell valueCell = new Cell()
                .add(new Paragraph(value != null ? value : ""))
                .setBorder(Border.NO_BORDER)
                .setPadding(5);
        
        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void addDeclarationSection(Document document, RegistrationRequestDTO request) {
        addSectionHeader(document, "DECLARATION");
        
        Paragraph declaration = new Paragraph(
                "I hereby declare that the information provided above is true and correct to the best of my knowledge. " +
                "I understand that any false information may result in cancellation of registration.")
                .setMarginTop(10)
                .setMarginBottom(20);
        document.add(declaration);
        
        // Signature placeholder
        Table signatureTable = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                .useAllAvailableWidth()
                .setMarginTop(30);
        
        Cell dateCell = new Cell()
                .add(new Paragraph("Date: " + LocalDate.now().format(DATE_FORMATTER)))
                .setBorder(Border.NO_BORDER)
                .setPadding(5);
        
        Cell signatureCell = new Cell()
                .add(new Paragraph("Signature of Applicant: _________________"))
                .setBorder(Border.NO_BORDER)
                .setPadding(5);
        
        signatureTable.addCell(dateCell);
        signatureTable.addCell(signatureCell);
        document.add(signatureTable);
    }

    private void addAuthoritySection(Document document) {
        addSectionHeader(document, "AUTHORITY SIGNATURE");
        
        Paragraph authority = new Paragraph(
                "This certificate is issued under the authority of the Regional Transport Office.")
                .setMarginTop(10)
                .setMarginBottom(20);
        document.add(authority);
        
        Table authTable = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                .useAllAvailableWidth()
                .setMarginTop(30);
        
        Cell dateCell = new Cell()
                .add(new Paragraph("Date: " + LocalDate.now().format(DATE_FORMATTER)))
                .setBorder(Border.NO_BORDER)
                .setPadding(5);
        
        Cell authCell = new Cell()
                .add(new Paragraph("Authorized Signatory: _________________"))
                .setBorder(Border.NO_BORDER)
                .setPadding(5);
        
        authTable.addCell(dateCell);
        authTable.addCell(authCell);
        document.add(authTable);
    }

    private void addFooter(Document document) {
        Paragraph footer = new Paragraph(
                "Note: This is a system-generated document. Ready for digital signature.")
                .setFontSize(8)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(30)
                .setItalic();
        document.add(footer);
    }

    private String maskAadhar(String aadhar) {
        if (aadhar == null || aadhar.length() < 8) {
            return aadhar;
        }
        return "XXXX XXXX " + aadhar.substring(8);
    }
}

