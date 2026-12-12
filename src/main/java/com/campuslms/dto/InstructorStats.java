package com.campuslms.dto;

public record InstructorStats(
        long courses,
        long publishedCourses,
        long students,
        long lessons,
        long quizzes,
        long assignments,
        long pendingSubmissions,
        long discussions,
        long quizAttempts
) {
}
