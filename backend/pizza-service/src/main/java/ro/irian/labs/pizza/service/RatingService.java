package ro.irian.labs.pizza.service;

import org.springframework.stereotype.Service;
import ro.irian.labs.pizza.domain.Rating;
import ro.irian.labs.pizza.domain.RatingJPARepository;

import java.util.List;

@Service
public class RatingService {
    private final RatingJPARepository ratingRepository;

    public RatingService(RatingJPARepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    // Get all ratings
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }

    // Save or update a rating
    public Rating saveRating(Rating rating) {
        return ratingRepository.save(rating);
    }

    // Get ratings by product type (optional)
    public List<Rating> getRatingsByType(String type) {
        return ratingRepository.findByType(type);
    }

    // Get rating for a specific product
    public List<Rating> getRatingsByProductId(String productId) {
        return ratingRepository.findByProductId(productId);
    }
}
