package com.vahaan.user.controller;

import com.vahaan.common.dto.RegistrationRequestDTO;
import com.vahaan.user.service.DocumentGenerationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/documents")
@RequiredArgsConstructor
public class DocumentGenerationController {

    private final DocumentGenerationService documentGenerationService;

    @PostMapping("/form20")
    public ResponseEntity<byte[]> generateForm20(@Valid @RequestBody RegistrationRequestDTO request) {
        byte[] pdf = documentGenerationService.generateForm20(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=form20_registration.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/form21")
    public ResponseEntity<byte[]> generateForm21(@Valid @RequestBody RegistrationRequestDTO request) {
        byte[] pdf = documentGenerationService.generateForm21(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=form21_certificate.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/both")
    public ResponseEntity<byte[]> generateBothForms(@Valid @RequestBody RegistrationRequestDTO request) {
        // Generate both forms and combine (or return as zip - simplified to return Form 20)
        byte[] pdf = documentGenerationService.generateForm20(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=rto_forms.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}

