package ro.irian.labs.pizza.web.lib;

import org.springframework.web.bind.annotation.*;
import ro.irian.labs.pizza.domain.Rating;
import ro.irian.labs.pizza.service.RatingService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200") // allow Angular requests
@RestController
@RequestMapping("/api")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    // GET all ratings
    @GetMapping("/rating")
    public List<Rating> getAllRatings() {
        return ratingService.getAllRatings();
    }

    // POST a rating
    @PostMapping("/rating")
    public Rating saveRating(@RequestBody Rating rating) {
        return ratingService.saveRating(rating);
    }

    // GET ratings by product type (optional)
    @GetMapping("/rating/type/{type}")
    public List<Rating> getRatingsByType(@PathVariable String type) {
        return ratingService.getRatingsByType(type);
    }

    // GET ratings for a specific product (optional)
    @GetMapping("/rating/product/{productId}")
    public List<Rating> getRatingsByProduct(@PathVariable String productId) {
        return ratingService.getRatingsByProductId(productId);
    }
}
