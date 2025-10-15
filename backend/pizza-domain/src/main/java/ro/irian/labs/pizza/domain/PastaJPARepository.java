package ro.irian.labs.pizza.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PastaJPARepository extends JpaRepository<Pasta,Long> {
    List<Pasta> findAllByNameContainsIgnoreCase(String nameContainsString);
    boolean existsByName(String name);
}
