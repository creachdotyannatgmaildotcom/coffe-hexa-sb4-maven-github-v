package org.formation.domain.model;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class Coffee {

    private @Nullable Long id;
    private String name;
    private int price;
    private final List<Review> reviews = new ArrayList<>();

    public Coffee(@Nullable Long id, String name, int price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public static Coffee newCoffee(String name, int price) {
        return new Coffee(null, name, price);
    }

    public void rename(String name) {
        this.name = name;
    }

    public void changePrice(int price) {
        this.price = price;
    }

    public void addReview(Review review) {
        reviews.add(review);
    }

    public @Nullable Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public List<Review> getReviews() {
        return List.copyOf(reviews);
    }
}
