package com.campuslms.service;

import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Course;
import com.campuslms.model.Material;
import com.campuslms.model.User;
import com.campuslms.repository.MaterialRepository;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final CourseService courseService;
    private final FileStorageService fileStorageService;
    private final SecurityService securityService;

    public MaterialService(MaterialRepository materialRepository,
                           CourseService courseService,
                           FileStorageService fileStorageService,
                           SecurityService securityService) {
        this.materialRepository = materialRepository;
        this.courseService = courseService;
        this.fileStorageService = fileStorageService;
        this.securityService = securityService;
    }

    @Transactional
    public Material upload(Long courseId, MultipartFile file, User instructor) {
        Course course = courseService.getOwnedCourse(courseId, instructor);
        FileStorageService.StoredFile stored = fileStorageService.store(file, "materials");
        Material material = new Material();
        material.setCourse(course);
        material.setFileName(stored.originalName());
        material.setStoredFileName(stored.storedName());
        material.setContentType(stored.contentType());
        material.setFileSize(stored.size());
        return materialRepository.save(material);
    }

    @Transactional(readOnly = true)
    public List<Material> forCourse(Course course) {
        return materialRepository.findByCourseOrderByUploadedAtDesc(course);
    }

    @Transactional(readOnly = true)
    public Material getForDownload(Long id, User viewer) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material not found."));
        securityService.requireCourseAccess(material.getCourse(), viewer);
        return material;
    }

    @Transactional
    public void delete(Long id, User instructor) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material not found."));
        securityService.requireCourseOwner(material.getCourse(), instructor);
        fileStorageService.delete(material.getStoredFileName());
        materialRepository.delete(material);
    }

    @Transactional(readOnly = true)
    public Resource load(Material material) {
        return fileStorageService.load(material.getStoredFileName());
    }
}
