package org.formation.adapter.out.persistence;


import org.formation.domain.model.Coffee;
import org.formation.domain.model.Review;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface CoffeePersistenceMapper {

    Coffee toDomain(CoffeeJpaEntity entity);

    Review toDomain(ReviewJpaEntity entity);

    @Mapping(target = "reviews", ignore = true)
    CoffeeJpaEntity toJpa(Coffee coffee);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    void updateJpa(@MappingTarget CoffeeJpaEntity target, Coffee source);
}