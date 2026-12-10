package org.microservices.favoriteservice.controller;

import org.microservices.favoriteservice.entity.Favorite;
import org.microservices.favoriteservice.service.FavoriteService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    // Ajouter un parfum aux favoris
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Favorite addFavorite(@Valid @RequestBody Favorite favorite) {
        return favoriteService.addFavorite(favorite);
    }

    // Afficher les favoris d'un client
    @GetMapping("/customer/{customerId}")
    public List<Favorite> getFavoritesByCustomer(
            @PathVariable Long customerId) {
        return favoriteService.getFavoritesByCustomer(customerId);
    }

    // Retirer un parfum des favoris
    @DeleteMapping("/customer/{customerId}/product/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFavorite(
            @PathVariable Long customerId,
            @PathVariable Long productId) {
        favoriteService.deleteFavorite(customerId, productId);
    }
}