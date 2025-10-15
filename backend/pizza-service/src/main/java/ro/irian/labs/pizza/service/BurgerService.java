package ro.irian.labs.pizza.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import ro.irian.labs.pizza.domain.Burger;
import ro.irian.labs.pizza.domain.BurgerJPARepository;
import ro.irian.labs.pizza.domain.CurrencyValue;
import ro.irian.labs.pizza.service.api.BurgerDTO;

import java.util.List;

@Service
public class BurgerService {
    private final BurgerJPARepository burgerRepository;

    public BurgerService(BurgerJPARepository burgerRepository) {
        this.burgerRepository = burgerRepository;
    }

    public List<Burger> getAllBurgers(){
        return burgerRepository.findAll();
    }

    public Burger getBurgerById(Long id){
        return burgerRepository.findById(id).orElseThrow();
    }

    @Transactional
    public Long saveBurger(BurgerDTO burgerDTO){
        Burger burger = new Burger();

        burger.setName(burgerDTO.getName());
        burger.setDescription(burgerDTO.getDescription());
        burger.setIngredients(burgerDTO.getIngredients());
        burger.setImageUrl(burgerDTO.getImageUrl());
        burger.setCurrencyValue(new CurrencyValue(burgerDTO.getPrice(), burgerDTO.getCurrency()));

        save(burger);
        return burger.getId();
    }

    public Long updateBurger(Long id, BurgerDTO burgerDTO){
        Burger burger = burgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Burger not found with id: " + id));

        burger.setName(burgerDTO.getName());
        burger.setDescription(burgerDTO.getDescription());
        burger.setIngredients(burgerDTO.getIngredients());
        burger.setImageUrl(burgerDTO.getImageUrl());
        burger.setCurrencyValue(new CurrencyValue(burgerDTO.getPrice(), burgerDTO.getCurrency()));

        save(burger);
        return burger.getId();
    }

    @Transactional
    public void deleteBurger(Long id){
        burgerRepository.deleteById(id);
    }

    public boolean existsByName(String value){
        return burgerRepository.existsByName(value);
    }

    public boolean isNameUniqueForBurger(Long burgerId, String name){
        // If buregrId is null, it's a new burger, so just check existence
        if(burgerId == null){
            return !burgerRepository.existsByName(name);
        }

        // For existing burger, check if any other burger has this name
        return burgerRepository.findAll().stream()
                .noneMatch(burger -> !burger.getId().equals(burgerId) && burger.getName().equals(name));
    }

    private void save(Burger burger){
        burgerRepository.save(burger);
    }
}
