package org.formation.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class NPlusOneTest {

    @Autowired
    private SpringDataCoffeeRepository repository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private EntityManagerFactory emf;

    @Test
    void findAllWithReviews_usesASingleQuery() {
        seedTwoCoffeesWithReviews();

        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        var coffees = repository.findAllWithReviews();
        coffees.forEach(c -> c.getReviews().size()); // force l'acces aux avis

        assertThat(coffees).hasSize(2);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    private void seedTwoCoffeesWithReviews() {
        for (int i = 0; i < 2; i++) {
            CoffeeJpaEntity coffee = new CoffeeJpaEntity();
            coffee.setName("Coffee " + i);
            coffee.setPrice(10);

            ReviewJpaEntity review = new ReviewJpaEntity();
            review.setAuthor("Author");
            review.setComment("Comment");
            review.setRating(5);
            review.setCoffee(coffee);
            coffee.getReviews().add(review);

            testEntityManager.persist(coffee);
        }
        testEntityManager.flush();
        testEntityManager.clear();
    }
}