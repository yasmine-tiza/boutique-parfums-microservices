
package org.microservices.reviewservice.service;

import org.microservices.reviewservice.client.CustomerClient;
import org.microservices.reviewservice.client.ProductClient;
import org.microservices.reviewservice.entity.Review;
import org.microservices.reviewservice.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    public ReviewService(
            ReviewRepository reviewRepository,
            CustomerClient customerClient,
            ProductClient productClient) {
        this.reviewRepository = reviewRepository;
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    // Ajouter un avis
    public Review addReview(Review review) {

        // Vérifier l'existence du client
        try {
            customerClient.getCustomerById(review.getCustomerId());
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Client inexistant ou service client indisponible.");
        }

        // Vérifier l'existence du parfum
        try {
            productClient.getProductById(review.getProductId());
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Parfum inexistant ou service produit indisponible.");
        }

        // Vérifier si le client a déjà publié un avis
        if (reviewRepository.existsByCustomerIdAndProductId(
                review.getCustomerId(), review.getProductId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ce client a déjà publié un avis sur ce parfum.");
        }

        return reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Review getReviewById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Avis introuvable."));
    }

    @Transactional(readOnly = true)
    public List<Review> getReviewsByProduct(Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    @Transactional(readOnly = true)
    public List<Review> getReviewsByCustomer(Long customerId) {
        return reviewRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public Double getAverageNoteByProduct(Long productId) {
        Double average = reviewRepository.calculateAverageNoteByProductId(productId);
        return average != null ? average : 0.0;
    }

    public Review updateReview(Long id, Review updatedReview) {
        Review review = getReviewById(id);
        review.setNote(updatedReview.getNote());
        review.setCommentaire(updatedReview.getCommentaire());
        return reviewRepository.save(review);
    }

    public void deleteReview(Long id) {
        Review review = getReviewById(id);
        reviewRepository.delete(review);
    }
}
