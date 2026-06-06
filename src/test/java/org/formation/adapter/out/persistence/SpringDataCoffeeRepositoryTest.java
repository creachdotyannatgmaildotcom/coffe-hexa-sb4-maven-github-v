package org.formation.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
class SpringDataCoffeeRepositoryTest {

    @Autowired
    private SpringDataCoffeeRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void persistedCoffeesAreFound() {
        CoffeeJpaEntity c1 = new CoffeeJpaEntity();
        c1.setName("Test");
        c1.setPrice(10);

        CoffeeJpaEntity c2 = new CoffeeJpaEntity();
        c2.setName("Test");
        c2.setPrice(22);

        entityManager.persist(c1);
        entityManager.persist(c2);
        entityManager.flush();
        entityManager.clear();

        List<CoffeeJpaEntity> all = repository.findAll();

        assertThat(all)
                .hasSize(2)
                .extracting(CoffeeJpaEntity::getName)
                .containsOnly("Test");
    }

    @Test
    void findAllWithReviews_loadsReviewsEagerly() {
        CoffeeJpaEntity coffee = new CoffeeJpaEntity();
        coffee.setName("Granador");
        coffee.setPrice(10);

        ReviewJpaEntity review = new ReviewJpaEntity();
        review.setAuthor("Ana");
        review.setComment("Intense");
        review.setRating(5);
        review.setCoffee(coffee);
        coffee.getReviews().add(review);

        entityManager.persist(coffee);
        entityManager.flush();
        entityManager.clear();

        List<CoffeeJpaEntity> all = repository.findAllWithReviews();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).getReviews()).hasSize(1);
    }
}