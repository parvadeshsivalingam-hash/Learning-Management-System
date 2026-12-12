package com.campuslms.web;

import com.campuslms.model.Certificate;
import com.campuslms.model.User;
import com.campuslms.service.CertificateService;
import com.campuslms.service.SecurityService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/student/certificates")
public class CertificateController {

    private final CertificateService certificateService;
    private final SecurityService securityService;

    public CertificateController(CertificateService certificateService, SecurityService securityService) {
        this.certificateService = certificateService;
        this.securityService = securityService;
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        User student = securityService.requireCurrentUser();
        Certificate certificate = certificateService.getForStudent(id, student);
        byte[] pdf = certificateService.generatePdf(certificate);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("certificate-" + certificate.getCertificateNumber() + ".pdf", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(pdf);
    }
}
