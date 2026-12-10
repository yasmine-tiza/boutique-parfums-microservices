package org.microservices.favoriteservice.service;

import org.microservices.favoriteservice.entity.Favorite;
import org.microservices.favoriteservice.repository.FavoriteRepository;
import org.microservices.favoriteservice.client.ProductClient;
import org.microservices.favoriteservice.client.CustomerClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import feign.FeignException;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ProductClient productClient;
    private final CustomerClient customerClient;

    // Ajouter un parfum aux favoris
    public Favorite addFavorite(Favorite favorite) {

        try {
            customerClient.getCustomerById(favorite.getCustomerId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Client introuvable");
        }

        try {
            productClient.getProductById(favorite.getProductId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Parfum introuvable");
        }

        if (favoriteRepository.existsByCustomerIdAndProductId(
                favorite.getCustomerId(), favorite.getProductId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ce parfum est déjà dans les favoris");
        }

        favorite.setId(null);
        return favoriteRepository.save(favorite);
    }

    // Afficher les favoris d'un client
    public List<Favorite> getFavoritesByCustomer(Long customerId) {
        return favoriteRepository.findByCustomerId(customerId);
    }

    // Retirer un parfum des favoris
    public void deleteFavorite(Long customerId, Long productId) {

        Favorite favorite = favoriteRepository
                .findByCustomerIdAndProductId(customerId, productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Favori introuvable"));

        favoriteRepository.delete(favorite);
    }
}