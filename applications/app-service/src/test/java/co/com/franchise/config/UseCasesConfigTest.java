package co.com.franchise.config;

import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import co.com.franchise.model.product.gateways.ProductRepository;
import co.com.franchise.usecase.branch.BranchUseCase;
import co.com.franchise.usecase.franchise.FranchiseUseCase;
import co.com.franchise.usecase.product.ProductUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class UseCasesConfigTest {

    @Test
    void shouldRegisterAllUseCasesAsBeans() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(TestConfig.class)) {
            assertNotNull(context.getBean(FranchiseUseCase.class));
            assertNotNull(context.getBean(BranchUseCase.class));
            assertNotNull(context.getBean(ProductUseCase.class));
        }
    }

    @Configuration
    @Import(UseCasesConfig.class)
    static class TestConfig {

        @Bean
        FranchiseRepository franchiseRepository() {
            return mock(FranchiseRepository.class);
        }

        @Bean
        BranchRepository branchRepository() {
            return mock(BranchRepository.class);
        }

        @Bean
        ProductRepository productRepository() {
            return mock(ProductRepository.class);
        }
    }
}
