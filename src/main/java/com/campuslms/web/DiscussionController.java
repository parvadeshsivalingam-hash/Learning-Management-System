package com.campuslms.web;

import com.campuslms.dto.ReplyForm;
import com.campuslms.dto.ThreadForm;
import com.campuslms.exception.BusinessException;
import com.campuslms.model.Course;
import com.campuslms.model.DiscussionThread;
import com.campuslms.model.User;
import com.campuslms.service.CourseService;
import com.campuslms.service.InteractionService;
import com.campuslms.service.SecurityService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/courses/{courseId}/discussions")
public class DiscussionController {

    private final CourseService courseService;
    private final InteractionService interactionService;
    private final SecurityService securityService;

    public DiscussionController(CourseService courseService,
                                InteractionService interactionService,
                                SecurityService securityService) {
        this.courseService = courseService;
        this.interactionService = interactionService;
        this.securityService = securityService;
    }

    @GetMapping
    public String discussions(@PathVariable Long courseId, Model model) {
        User user = securityService.requireCurrentUser();
        Course course = courseService.getById(courseId);
        List<DiscussionThread> threads = interactionService.threadsFor(course, user);
        Map<Long, Long> replyCounts = new LinkedHashMap<>();
        for (DiscussionThread thread : threads) {
            replyCounts.put(thread.getId(), interactionService.replyCount(thread));
        }
        model.addAttribute("course", course);
        model.addAttribute("threads", threads);
        model.addAttribute("replyCounts", replyCounts);
        return "discussion/list";
    }

    @GetMapping("/new")
    public String newThread(@PathVariable Long courseId, Model model) {
        User user = securityService.requireCurrentUser();
        Course course = courseService.getById(courseId);
        securityService.requireCourseAccess(course, user);
        model.addAttribute("course", course);
        model.addAttribute("threadForm", new ThreadForm());
        return "discussion/thread-form";
    }

    @PostMapping
    public String createThread(@PathVariable Long courseId,
                               @Valid @ModelAttribute("threadForm") ThreadForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User user = securityService.requireCurrentUser();
        Course course = courseService.getById(courseId);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", course);
            return "discussion/thread-form";
        }
        DiscussionThread thread = interactionService.createThread(courseId, form, user);
        redirectAttributes.addFlashAttribute("success", "Discussion started.");
        return "redirect:/courses/" + courseId + "/discussions/" + thread.getId();
    }

    @GetMapping("/{threadId}")
    public String thread(@PathVariable Long courseId,
                         @PathVariable Long threadId,
                         Model model) {
        User user = securityService.requireCurrentUser();
        DiscussionThread thread = interactionService.getThread(threadId, user);
        if (!thread.getCourse().getId().equals(courseId)) {
            throw new BusinessException("This discussion does not belong to the selected course.");
        }
        model.addAttribute("course", thread.getCourse());
        model.addAttribute("thread", thread);
        model.addAttribute("replies", interactionService.repliesFor(thread));
        model.addAttribute("replyForm", new ReplyForm());
        return "discussion/thread";
    }

    @PostMapping("/{threadId}/reply")
    public String reply(@PathVariable Long courseId,
                        @PathVariable Long threadId,
                        @Valid @ModelAttribute("replyForm") ReplyForm form,
                        BindingResult bindingResult,
                        RedirectAttributes redirectAttributes) {
        User user = securityService.requireCurrentUser();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Reply cannot be empty.");
            return "redirect:/courses/" + courseId + "/discussions/" + threadId;
        }
        interactionService.reply(threadId, form, user);
        redirectAttributes.addFlashAttribute("success", "Reply posted.");
        return "redirect:/courses/" + courseId + "/discussions/" + threadId;
    }

    @PostMapping("/{threadId}/delete")
    public String deleteThread(@PathVariable Long courseId,
                               @PathVariable Long threadId,
                               RedirectAttributes redirectAttributes) {
        User user = securityService.requireCurrentUser();
        try {
            interactionService.deleteThread(threadId, user);
            redirectAttributes.addFlashAttribute("success", "Discussion deleted.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/courses/" + courseId + "/discussions";
    }
}
