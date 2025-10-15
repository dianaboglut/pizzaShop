package ro.irian.labs.pizza.domain;

import jakarta.persistence.*;

@Entity
@Table
public class Burger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 500)
    private String description;
    private String imageUrl;
    private String ingredients;
    @Embedded
    private CurrencyValue currencyValue;

    public Burger() {}

    public Burger(Long id, String name, Double price) {
        this.id = id;
        this.name = name;
        this.currencyValue = new CurrencyValue(price, CurrencyType.RON);
    }

    public Burger(Long id, String name, String description, String imageUrl, String ingredients,Double price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.ingredients = ingredients;
        this.currencyValue = new CurrencyValue(price, CurrencyType.RON);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public CurrencyValue getCurrencyValue() {
        return currencyValue;
    }

    public void setCurrencyValue(CurrencyValue currencyValue) {
        this.currencyValue = currencyValue;
    }
}
