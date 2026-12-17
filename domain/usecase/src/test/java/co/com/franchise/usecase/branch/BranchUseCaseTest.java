package co.com.franchise.usecase.branch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchUseCaseTest {

    @Mock
    private BranchRepository branchRepository;
    @Mock
    private FranchiseRepository franchiseRepository;
    @InjectMocks
    private BranchUseCase branchUseCase;

    @Test
    void shouldAddBranchToExistingFranchise() {
        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Nequi Coffee").build()));
        when(branchRepository.save(any(Branch.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(branchUseCase.addToFranchise("f1", "North"))
                .expectNextMatches(branch -> branch.getName().equals("North") && branch.getFranchiseId().equals("f1"))
                .verifyComplete();
    }

    @Test
    void shouldFailAddingBranchWhenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(branchUseCase.addToFranchise("missing", "North"))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.FRANCHISE_NOT_FOUND))
                .verify();

        verify(branchRepository, never()).save(any());
    }

    @Test
    void shouldUpdateBranchName() {
        when(branchRepository.findById("b1"))
                .thenReturn(Mono.just(Branch.builder().id("b1").name("North").franchiseId("f1").build()));
        when(branchRepository.save(any(Branch.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(branchUseCase.updateName("b1", "North Mall"))
                .expectNextMatches(branch -> branch.getName().equals("North Mall") && branch.getFranchiseId().equals("f1"))
                .verifyComplete();
    }

    @Test
    void shouldFailUpdatingNameWhenBranchDoesNotExist() {
        when(branchRepository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(branchUseCase.updateName("missing", "North Mall"))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.BRANCH_NOT_FOUND))
                .verify();
    }

    private boolean hasErrorMessage(Throwable error, BusinessErrorMessage expected) {
        return error instanceof BusinessException exception && exception.getErrorMessage() == expected;
    }
}
