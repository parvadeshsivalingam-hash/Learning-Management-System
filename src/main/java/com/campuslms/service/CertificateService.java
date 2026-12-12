package com.campuslms.service;

import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Certificate;
import com.campuslms.model.Course;
import com.campuslms.model.Enrollment;
import com.campuslms.model.User;
import com.campuslms.repository.CertificateRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final NotificationService notificationService;

    public CertificateService(CertificateRepository certificateRepository,
                              NotificationService notificationService) {
        this.certificateRepository = certificateRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public Certificate issueIfEligible(Enrollment enrollment) {
        if (enrollment == null || enrollment.getProgress() < 100) {
            return null;
        }
        if (certificateRepository.existsByStudentAndCourse(enrollment.getStudent(), enrollment.getCourse())) {
            return certificateRepository.findByStudentAndCourse(enrollment.getStudent(), enrollment.getCourse())
                    .orElse(null);
        }

        Certificate certificate = new Certificate();
        certificate.setStudent(enrollment.getStudent());
        certificate.setCourse(enrollment.getCourse());
        certificate.setCertificateNumber(nextNumber());
        Certificate saved = certificateRepository.save(certificate);

        notificationService.notify(
                enrollment.getStudent(),
                "Congratulations! Your certificate for " + enrollment.getCourse().getTitle() + " is ready.",
                "/student/certificates"
        );
        return saved;
    }

    private String nextNumber() {
        String number;
        do {
            number = "CL-" + java.time.Year.now() + "-"
                    + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        } while (certificateRepository.findByCertificateNumber(number).isPresent());
        return number;
    }

    @Transactional(readOnly = true)
    public List<Certificate> forStudent(User student) {
        return certificateRepository.findByStudentOrderByIssuedAtDesc(student);
    }

    @Transactional(readOnly = true)
    public Certificate findForStudentAndCourse(User student, Course course) {
        return certificateRepository.findByStudentAndCourse(student, course).orElse(null);
    }

    @Transactional(readOnly = true)
    public Certificate getForStudent(Long id, User student) {
        Certificate certificate = certificateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found."));
        if (!certificate.getStudent().getId().equals(student.getId())) {
            throw new BusinessException("This certificate does not belong to your account.");
        }
        return certificate;
    }

    @Transactional(readOnly = true)
    public Certificate verify(String certificateNumber) {
        if (certificateNumber == null || certificateNumber.isBlank()) {
            throw new BusinessException("Enter a certificate number to verify.");
        }
        return certificateRepository.findByCertificateNumber(certificateNumber.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("No certificate was found with that number."));
    }

    @Transactional(readOnly = true)
    public byte[] generatePdf(Certificate certificate) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Rectangle pageSize = PageSize.A4.rotate();
            Document document = new Document(pageSize, 42, 42, 42, 42);
            PdfWriter writer = PdfWriter.getInstance(document, output);
            document.open();

            drawBorder(writer, pageSize);

            BaseFont baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
            BaseFont boldFont = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);

            Color navy = new Color(15, 43, 74);
            Color gold = new Color(184, 134, 46);
            Color grey = new Color(90, 100, 112);

            addCentered(document, "CAMPUSLEARN", new Font(baseFont, 14, Font.BOLD, gold), 0);
            addCentered(document, "CERTIFICATE OF COMPLETION", new Font(boldFont, 32, Font.BOLD, navy), 28);
            addCentered(document, "This certificate is proudly presented to", new Font(baseFont, 13, Font.NORMAL, grey), 34);
            addCentered(document, certificate.getStudent().getFullName(), new Font(boldFont, 30, Font.BOLD, navy), 18);
            addCentered(document, "for successfully completing the course", new Font(baseFont, 13, Font.NORMAL, grey), 22);
            addCentered(document, certificate.getCourse().getTitle(), new Font(boldFont, 20, Font.BOLD, gold), 12);
            addCentered(document, "Instructor: " + certificate.getCourse().getInstructor().getFullName(),
                    new Font(baseFont, 12, Font.NORMAL, grey), 30);

            String issued = certificate.getIssuedAt().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            addCentered(document, "Issued on " + issued, new Font(baseFont, 12, Font.NORMAL, grey), 8);
            addCentered(document, "Certificate ID: " + certificate.getCertificateNumber(),
                    new Font(baseFont, 10, Font.NORMAL, grey), 8);
            addCentered(document, "Verify at: /verify-certificate",
                    new Font(baseFont, 9, Font.NORMAL, grey), 6);

            document.close();
            return output.toByteArray();
        } catch (Exception ex) {
            throw new BusinessException("Could not generate the certificate PDF. Please try again.");
        }
    }

    private void addCentered(Document document, String text, Font font, float spacingBefore) throws Exception {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setAlignment(Element.ALIGN_CENTER);
        paragraph.setSpacingBefore(spacingBefore);
        document.add(paragraph);
    }

    private void drawBorder(PdfWriter writer, Rectangle pageSize) {
        PdfContentByte canvas = writer.getDirectContent();
        canvas.setColorStroke(new Color(15, 43, 74));
        canvas.setLineWidth(4f);
        canvas.rectangle(22, 22, pageSize.getWidth() - 44, pageSize.getHeight() - 44);
        canvas.stroke();

        canvas.setColorStroke(new Color(184, 134, 46));
        canvas.setLineWidth(1.5f);
        canvas.rectangle(32, 32, pageSize.getWidth() - 64, pageSize.getHeight() - 64);
        canvas.stroke();
    }
}
