package com.campuslms.web;

import com.campuslms.model.Material;
import com.campuslms.model.Submission;
import com.campuslms.model.User;
import com.campuslms.service.AssignmentService;
import com.campuslms.service.FileStorageService;
import com.campuslms.service.MaterialService;
import com.campuslms.service.SecurityService;
import org.springframework.core.io.Resource;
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
@RequestMapping("/files")
public class FileController {

    private final MaterialService materialService;
    private final AssignmentService assignmentService;
    private final FileStorageService fileStorageService;
    private final SecurityService securityService;

    public FileController(MaterialService materialService,
                          AssignmentService assignmentService,
                          FileStorageService fileStorageService,
                          SecurityService securityService) {
        this.materialService = materialService;
        this.assignmentService = assignmentService;
        this.fileStorageService = fileStorageService;
        this.securityService = securityService;
    }

    @GetMapping("/materials/{id}")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable Long id) {
        User user = securityService.requireCurrentUser();
        Material material = materialService.getForDownload(id, user);
        Resource resource = materialService.load(material);
        return download(resource, material.getFileName(), material.getContentType());
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<Resource> downloadSubmission(@PathVariable Long id) {
        User user = securityService.requireCurrentUser();
        Submission submission = assignmentService.getSubmissionForDownload(id, user);
        Resource resource = fileStorageService.load(submission.getStoredFileName());
        return download(resource, submission.getFileName(), submission.getContentType());
    }

    private ResponseEntity<Resource> download(Resource resource, String fileName, String contentType) {
        MediaType mediaType;
        try {
            mediaType = contentType == null || contentType.isBlank()
                    ? MediaType.APPLICATION_OCTET_STREAM
                    : MediaType.parseMediaType(contentType);
        } catch (Exception ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(resource);
    }
}
