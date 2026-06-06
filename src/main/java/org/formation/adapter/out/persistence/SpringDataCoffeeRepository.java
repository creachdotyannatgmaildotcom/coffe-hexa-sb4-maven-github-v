package org.formation.adapter.out.persistence;

import java.util.List;

import org.formation.adapter.in.web.dto.CoffeeDto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.web.bind.annotation.GetMapping;

public interface SpringDataCoffeeRepository extends JpaRepository<CoffeeJpaEntity, Long> {

    @EntityGraph(attributePaths = "reviews")
    @Query("select distinct c from CoffeeJpaEntity c")
    List<CoffeeJpaEntity> findAllWithReviews();


}