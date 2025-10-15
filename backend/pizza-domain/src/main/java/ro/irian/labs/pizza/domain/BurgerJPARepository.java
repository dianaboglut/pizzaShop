package ro.irian.labs.pizza.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BurgerJPARepository extends JpaRepository<Burger, Long> {
    List<Burger> findAllByNameContainsIgnoreCase(String nameContainsString);

    boolean existsByName(String name);
}
