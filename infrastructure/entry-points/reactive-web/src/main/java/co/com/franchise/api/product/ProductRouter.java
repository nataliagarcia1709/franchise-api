package co.com.franchise.api.product;

import co.com.franchise.api.dto.CreateProductRequest;
import co.com.franchise.api.dto.ErrorResponse;
import co.com.franchise.api.dto.NameRequest;
import co.com.franchise.api.dto.ProductResponse;
import co.com.franchise.api.dto.StockRequest;
import co.com.franchise.api.error.ErrorHandlingFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ProductRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(path = "/api/branches/{branchId}/products", method = RequestMethod.POST,
                    beanClass = ProductHandler.class, beanMethod = "addToBranch",
                    operation = @Operation(operationId = "addProduct", summary = "Add a product to a branch",
                            tags = "Products",
                            parameters = @Parameter(in = ParameterIn.PATH, name = "branchId", required = true),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = CreateProductRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Product created",
                                            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Invalid name or stock",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Branch not found",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            })),
            @RouterOperation(path = "/api/branches/{branchId}/products/{productId}", method = RequestMethod.DELETE,
                    beanClass = ProductHandler.class, beanMethod = "removeFromBranch",
                    operation = @Operation(operationId = "removeProduct", summary = "Remove a product from a branch",
                            tags = "Products",
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "branchId", required = true),
                                    @Parameter(in = ParameterIn.PATH, name = "productId", required = true)
                            },
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Product removed"),
                                    @ApiResponse(responseCode = "404", description = "Product not found in the branch",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            })),
            @RouterOperation(path = "/api/products/{productId}/stock", method = RequestMethod.PATCH,
                    beanClass = ProductHandler.class, beanMethod = "updateStock",
                    operation = @Operation(operationId = "updateProductStock", summary = "Update the stock of a product",
                            tags = "Products",
                            parameters = @Parameter(in = ParameterIn.PATH, name = "productId", required = true),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = StockRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Stock updated",
                                            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Invalid stock",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Product not found",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            })),
            @RouterOperation(path = "/api/products/{productId}/name", method = RequestMethod.PATCH,
                    beanClass = ProductHandler.class, beanMethod = "updateName",
                    operation = @Operation(operationId = "updateProductName", summary = "Update the name of a product",
                            tags = "Products",
                            parameters = @Parameter(in = ParameterIn.PATH, name = "productId", required = true),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = NameRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Product updated",
                                            content = @Content(schema = @Schema(implementation = ProductResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Invalid name",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Product not found",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }))
    })
    public RouterFunction<ServerResponse> productRoutes(ProductHandler handler, ErrorHandlingFilter errorFilter) {
        return route(POST("/api/branches/{branchId}/products"), handler::addToBranch)
                .andRoute(DELETE("/api/branches/{branchId}/products/{productId}"), handler::removeFromBranch)
                .andRoute(PATCH("/api/products/{productId}/stock"), handler::updateStock)
                .andRoute(PATCH("/api/products/{productId}/name"), handler::updateName)
                .filter(errorFilter);
    }
}
