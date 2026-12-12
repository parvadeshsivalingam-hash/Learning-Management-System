package com.campuslms.dto;

public record AdminStats(
        long totalUsers,
        long students,
        long instructors,
        long totalCourses,
        long publishedCourses,
        long pendingCourses,
        long enrollments,
        long completedEnrollments,
        long certificates,
        double averageProgress,
        long quizAttempts,
        long pendingSubmissions
) {
}
