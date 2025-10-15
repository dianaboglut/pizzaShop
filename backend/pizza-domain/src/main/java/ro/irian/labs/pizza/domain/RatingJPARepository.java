package ro.irian.labs.pizza.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingJPARepository extends JpaRepository<Rating, Long> {
    List<Rating> findByType(String type);          // all ratings of a type
    List<Rating> findByProductId(String productId); // ratings for a specific product
}
