
package org.microservices.reviewservice.controller;

import jakarta.validation.Valid;
import org.microservices.reviewservice.entity.Review;
import org.microservices.reviewservice.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Ajouter un avis
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Review addReview(@Valid @RequestBody Review review) {
        return reviewService.addReview(review);
    }

    // Récupérer tous les avis
    @GetMapping
    public List<Review> getAllReviews() {
        return reviewService.getAllReviews();
    }

    // Récupérer un avis par son ID
    @GetMapping("/{id}")
    public Review getReviewById(@PathVariable Long id) {
        return reviewService.getReviewById(id);
    }

    // Récupérer les avis d'un parfum
    @GetMapping("/product/{productId}")
    public List<Review> getReviewsByProduct(@PathVariable Long productId) {
        return reviewService.getReviewsByProduct(productId);
    }

    // Récupérer les avis d'un client
    @GetMapping("/customer/{customerId}")
    public List<Review> getReviewsByCustomer(@PathVariable Long customerId) {
        return reviewService.getReviewsByCustomer(customerId);
    }

    // Modifier un avis
    @PutMapping("/{id}")
    public Review updateReview(
            @PathVariable Long id,
            @Valid @RequestBody Review review) {
        return reviewService.updateReview(id, review);
    }

    // Supprimer un avis
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
    }
    // Calculer la note moyenne d'un parfum
    @GetMapping("/product/{productId}/average")
    public Double getAverageNoteByProduct(@PathVariable Long productId) {
        return reviewService.getAverageNoteByProduct(productId);
    }
}
