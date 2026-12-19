package co.com.franchise.api.branch;

import co.com.franchise.api.dto.BranchResponse;
import co.com.franchise.api.dto.ErrorResponse;
import co.com.franchise.api.dto.NameRequest;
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

import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class BranchRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(path = "/api/franchises/{franchiseId}/branches", method = RequestMethod.POST,
                    beanClass = BranchHandler.class, beanMethod = "addToFranchise",
                    operation = @Operation(operationId = "addBranch", summary = "Add a branch to a franchise",
                            tags = "Branches",
                            parameters = @Parameter(in = ParameterIn.PATH, name = "franchiseId", required = true),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = NameRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Branch created",
                                            content = @Content(schema = @Schema(implementation = BranchResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Invalid name",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Franchise not found",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            })),
            @RouterOperation(path = "/api/branches/{branchId}/name", method = RequestMethod.PATCH,
                    beanClass = BranchHandler.class, beanMethod = "updateName",
                    operation = @Operation(operationId = "updateBranchName", summary = "Update the name of a branch",
                            tags = "Branches",
                            parameters = @Parameter(in = ParameterIn.PATH, name = "branchId", required = true),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = NameRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Branch updated",
                                            content = @Content(schema = @Schema(implementation = BranchResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Invalid name",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Branch not found",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }))
    })
    public RouterFunction<ServerResponse> branchRoutes(BranchHandler handler, ErrorHandlingFilter errorFilter) {
        return route(POST("/api/franchises/{franchiseId}/branches"), handler::addToFranchise)
                .andRoute(PATCH("/api/branches/{branchId}/name"), handler::updateName)
                .filter(errorFilter);
    }
}
