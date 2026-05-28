package com.company.franchise.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.company.franchise.application.usecase.AddBranchUseCase;
import com.company.franchise.application.usecase.AddProductUseCase;
import com.company.franchise.application.usecase.CreateFranchiseUseCase;
import com.company.franchise.application.usecase.DeleteProductUseCase;
import com.company.franchise.application.usecase.FindTopStockProductsUseCase;
import com.company.franchise.application.usecase.GetAllFranchisesUseCase;
import com.company.franchise.application.usecase.GetFranchiseUseCase;
import com.company.franchise.application.usecase.UpdateBranchNameUseCase;
import com.company.franchise.application.usecase.UpdateFranchiseNameUseCase;
import com.company.franchise.application.usecase.UpdateProductNameUseCase;
import com.company.franchise.application.usecase.UpdateProductStockUseCase;
import com.company.franchise.domain.repository.FranchiseRepository;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreateFranchiseUseCase createFranchiseUseCase(FranchiseRepository franchiseRepository) {
        return new CreateFranchiseUseCase(franchiseRepository);
    }

    @Bean
    public GetAllFranchisesUseCase getAllFranchisesUseCase(FranchiseRepository franchiseRepository) {
        return new GetAllFranchisesUseCase(franchiseRepository);
    }

    @Bean
    public UpdateFranchiseNameUseCase updateFranchiseNameUseCase(FranchiseRepository franchiseRepository) {
        return new UpdateFranchiseNameUseCase(franchiseRepository);
    }

    @Bean
    public AddBranchUseCase addBranchUseCase(FranchiseRepository franchiseRepository) {
        return new AddBranchUseCase(franchiseRepository);
    }

    @Bean
    public UpdateBranchNameUseCase updateBranchNameUseCase(FranchiseRepository franchiseRepository) {
        return new UpdateBranchNameUseCase(franchiseRepository);
    }

    @Bean
    public AddProductUseCase addProductUseCase(FranchiseRepository franchiseRepository) {
        return new AddProductUseCase(franchiseRepository);
    }

    @Bean
    public UpdateProductStockUseCase updateProductStockUseCase(FranchiseRepository franchiseRepository) {
        return new UpdateProductStockUseCase(franchiseRepository);
    }

    @Bean
    public UpdateProductNameUseCase updateProductNameUseCase(FranchiseRepository franchiseRepository) {
        return new UpdateProductNameUseCase(franchiseRepository);
    }

    @Bean
    public DeleteProductUseCase deleteProductUseCase(FranchiseRepository franchiseRepository) {
        return new DeleteProductUseCase(franchiseRepository);
    }

    @Bean
    public FindTopStockProductsUseCase findTopStockProductsUseCase(FranchiseRepository franchiseRepository) {
        return new FindTopStockProductsUseCase(franchiseRepository);
    }

    @Bean
    public GetFranchiseUseCase getFranchiseUseCase(FranchiseRepository franchiseRepository) {
        return new GetFranchiseUseCase(franchiseRepository);
    }
}
