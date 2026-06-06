package org.formation.adapter.in.web;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.List;
import java.util.Optional;
import org.formation.adapter.in.web.dto.CoffeeDto;
import org.formation.domain.model.Coffee;
import org.formation.domain.port.in.CoffeeUpdate;
import org.formation.domain.port.in.ManageCoffeeUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@WebMvcTest(CoffeeController.class)
@Import(CoffeeWebMapperImpl.class)
class CoffeeControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private ManageCoffeeUseCase useCase;

    @Test
    void all_returns200WithList() {
        given(useCase.listCoffees()).willReturn(List.of(
                new Coffee(1L, "Espresso", 10),
                new Coffee(2L, "Latte", 15)
        ));

        assertThat(mvc.get().uri("/coffees"))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.length()", p -> p.assertThat().isEqualTo(2))
                .hasPathSatisfying("$[0].name", p -> p.assertThat().isEqualTo("Espresso"))
                .hasPathSatisfying("$[1].name", p -> p.assertThat().isEqualTo("Latte"));

        then(useCase).should().listCoffees();
    }
    @Test
    void byId_whenMissing_returns404() {
        given(useCase.getCoffee(99L)).willReturn(Optional.empty());

        assertThat(mvc.get().uri("/coffees/99")).hasStatus(HttpStatus.NOT_FOUND);

        then(useCase).should().getCoffee(99L);
    }
    @Test
    void create_valid_returns201WithLocation() {
        given(useCase.createCoffee(any(), eq(12)))
                .willReturn(new Coffee(42L, "Cappuccino", 12));

        MvcTestResult result = mvc.post().uri("/coffees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "Cappuccino", "price": 12 }
                        """)
                .exchange();

        assertThat(result)
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .convertTo(CoffeeDto.class)
                .satisfies(dto -> {
                    assertThat(dto.id()).isEqualTo(42L);
                    assertThat(dto.name()).isEqualTo("Cappuccino");
                });

        assertThat(result.getResponse().getHeader("Location")).contains("/coffees/42");
    }
    @Test
    void create_invalid_returns400ProblemDetail() {
        assertThat(mvc.post().uri("/coffees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "price": -1 }
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .hasPathSatisfying("$.status", p -> p.assertThat().isEqualTo(400))
                .hasPathSatisfying("$.title", p -> p.assertThat().isEqualTo("Validation failed"))
                .hasPathSatisfying("$.errors.name", p -> p.assertThat().isEqualTo("Coffee name cannot be null"))
                .hasPathSatisfying("$.errors.price", p -> p.assertThat().isEqualTo("Price should be positive"));

        then(useCase).shouldHaveNoInteractions();
    }

    @Test
    void patch_whenFound_returns200() {
        given(useCase.updateCoffee(eq(1L), any(CoffeeUpdate.class)))
                .willReturn(Optional.of(new Coffee(1L, "Espresso Updated", 20)));

        assertThat(mvc.patch().uri("/coffees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "Espresso Updated", "price": 20 }
                        """))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.name", p -> p.assertThat().isEqualTo("Espresso Updated"))
                .hasPathSatisfying("$.price", p -> p.assertThat().isEqualTo(20));
    }

}