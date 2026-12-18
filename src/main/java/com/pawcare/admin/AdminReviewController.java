package com.pawcare.admin;

import com.pawcare.entity.Review;
import com.pawcare.repository.ReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    private final ReviewRepository reviews;

    public AdminReviewController(ReviewRepository reviews) {
        this.reviews = reviews;
    }

    @GetMapping("/all-reviews")
    public String allReviews(Model model) {
        model.addAttribute("allReviews", reviews.findAll());
        return "admin/all-reviews";
    }

    @GetMapping("/flagged-reviews")
    public String flaggedReviews(Model model) {
        model.addAttribute("flaggedReviews", reviews.findByFlagged(true));
        return "admin/flagged-reviews";
    }

    @PutMapping("/{id}/flag")
    public ResponseEntity<String> flag(@PathVariable Long id) {
        setFlagged(id, true);
        return ResponseEntity.ok("Review flagged.");
    }

    @PutMapping("/{id}/dismiss")
    public ResponseEntity<String> dismiss(@PathVariable Long id) {
        setFlagged(id, false);
        return ResponseEntity.ok("Review dismissed.");
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        reviews.delete(find(id));
        return ResponseEntity.ok("Review deleted.");
    }

    private Review find(Long id) {
        return reviews.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
    }

    private void setFlagged(Long id, boolean flagged) {
        Review review = find(id);
        review.setFlagged(flagged);
        reviews.save(review);
    }
}
