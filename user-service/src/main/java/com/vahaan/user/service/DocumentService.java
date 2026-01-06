package com.vahaan.user.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.vahaan.common.dto.VehicleDTO;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class DocumentService {

    public byte[] generateRtoForm16(VehicleDTO vehicle, String ownerName) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("FORM 16 - RTO AUTOMATION"));
            document.add(new Paragraph("Vehicle Reg: " + vehicle.getRegNumber()));
            document.add(new Paragraph("Owner Name: " + ownerName));
            document.add(new Paragraph("VIN: " + vehicle.getVin()));
            document.add(new Paragraph("State: " + vehicle.getStateCode()));
            
            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
        return baos.toByteArray();
    }
}

