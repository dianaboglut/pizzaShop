package ro.irian.labs.pizza.web.lib;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ro.irian.labs.pizza.domain.Pizza;
import ro.irian.labs.pizza.service.api.PizzaDTO;
import ro.irian.labs.pizza.service.api.PizzaService;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@RestController
@RequestMapping("pizza")
public class PizzaController {

    public final PizzaService pizzaService;

    public PizzaController(PizzaService pizzaService) {
        this.pizzaService = pizzaService;
    }

    @GetMapping()
    public List<Pizza> getAllPizza() {
        return pizzaService.getAllPizzas();
    }

    @GetMapping("/{pizzaId}")
    public Pizza getPizzaById(@PathVariable Long pizzaId) {
        return  pizzaService.getPizzaById(pizzaId);
    }

    @GetMapping("/filter")
    public List<Pizza> getPagedPizza(@RequestParam String nameContainsString) {
        return pizzaService.getPizzaByNameContains(nameContainsString);
    }

    @GetMapping("/paged")
    public Page<Pizza> getPagedPizza(Pageable pageable) {
        return pizzaService.getPagedPizzas(pageable);
    }

    @PostMapping
    @Secured("ROLE_ADMIN")
    public ResponseEntity<?> savePizza(@RequestBody @Valid PizzaDTO pizzaDTO) {
        Long id;
        
        if (pizzaDTO.getId() != null) {
            // Update existing pizza
            id = pizzaService.updatePizza(pizzaDTO.getId(), pizzaDTO);
        } else {
            // Create new pizza
            id = pizzaService.savePizza(pizzaDTO);
        }

        URI location = URI.create("/pizza/" + id);
        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{pizzaId}")
    @Secured("ROLE_ADMIN")
    public ResponseEntity<?> updatePizza(@PathVariable Long pizzaId, @RequestBody @Valid PizzaDTO pizzaDTO) {
        // Set the ID from path to ensure consistency
        pizzaDTO.setId(pizzaId);
        pizzaService.updatePizza(pizzaId, pizzaDTO);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{pizzaId}")
    @Secured("ROLE_ADMIN")
    public ResponseEntity<?> deletePizza(@PathVariable Long pizzaId) {
        try {
            pizzaService.deletePizza(pizzaId);
            return ResponseEntity.ok().build();
        } catch (IllegalStateException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Cannot delete pizza. It is currently in active orders."));
        }
    }

    @GetMapping("/filtered_pizza")
    public List<Pizza> getFilteredPizza(@RequestParam Map<String, String> filters) {
        List<Pizza> pizzas = pizzaService.getAllPizzas();

        if (filters.isEmpty()) {
            return pizzas;
        }

        List<Predicate<Pizza>> predicates = filters.entrySet().stream()
                .filter(entry -> entry.getValue() != null && !entry.getValue().trim().isEmpty())
                .map(entry -> buildPredicate(entry.getKey(), entry.getValue()))
                .filter(Objects::nonNull)
                .toList();

        return pizzas.stream()
                .filter(p -> predicates.stream().allMatch(pred -> pred.test(p)))
                .collect(Collectors.toList());
    }

    private Predicate<Pizza> buildPredicate(String key, String rawValue) {
        String field;
        boolean like;
        boolean equal;

        if (key.matches(".+\\[like\\]$")) {
            equal = false;
            field = key.replace("[like]", "");
            like = true;
        } else {
            like = false;
            if (key.matches(".+\\[equal\\]$")) {
                field = key.replace("[equal]", "");
                equal = true;
            } else {
                // Simple equality if no operator is specified
                field = key;
                equal = true;
            }
        }

        final String finalField = field;
        final String value = rawValue;

        return pizza -> {
            Object fieldValue = extractFieldValue(pizza, finalField);
            if (fieldValue == null) return false;

            String fieldStr = fieldValue.toString();

            if (like) {
                if("name".equalsIgnoreCase(finalField))
                    return fieldStr.toLowerCase().startsWith(value.toLowerCase());
                else if("description".equalsIgnoreCase(finalField))
                    return fieldStr.toLowerCase().contains(value.toLowerCase());
                else
                    return fieldStr.toLowerCase().contains(value.toLowerCase());
            } else if (equal) {

                if ("price".equalsIgnoreCase(finalField)) {
                    return fieldStr.startsWith(value);
                }

                if (fieldValue instanceof Number) {
                    try {
                        BigDecimal fieldNumber = new BigDecimal(fieldValue.toString());
                        BigDecimal filterNumber = new BigDecimal(value);
                        return fieldNumber.compareTo(filterNumber) == 0;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                }

                return fieldStr.equalsIgnoreCase(value);
            }
            return false;
        };
    }

    private Object extractFieldValue(Pizza pizza, String fieldName) {
        try {
            Field field = Pizza.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(pizza);
        } catch (NoSuchFieldException e) {
            if ("price".equals(fieldName) || "currency".equals(fieldName)) {
                try {
                    Field cvField = Pizza.class.getDeclaredField("currencyValue");
                    cvField.setAccessible(true);
                    Object currencyValue = cvField.get(pizza);
                    if (currencyValue != null) {
                        Field nested = currencyValue.getClass().getDeclaredField(fieldName);
                        nested.setAccessible(true);
                        return nested.get(currencyValue);
                    }
                } catch (Exception ignored) {}
            }

            // Original logic for currencyValue.*
            if (fieldName.startsWith("currencyValue.")) {
                String nestedField = fieldName.substring("currencyValue.".length());
                try {
                    Field cvField = Pizza.class.getDeclaredField("currencyValue");
                    cvField.setAccessible(true);
                    Object currencyValue = cvField.get(pizza);
                    if (currencyValue != null) {
                        Field nested = currencyValue.getClass().getDeclaredField(nestedField);
                        nested.setAccessible(true);
                        return nested.get(currencyValue);
                    }
                } catch (Exception ignored) {}
            }

            return null;
        } catch (Exception e) {
            return null;
        }
    }

}
