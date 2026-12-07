package project;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import project.api.conceptualapi.ComputeResponse;
import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.conceptualapi.ComputeWorkerImplementation;

public class TestComputeWorkerEdgeCases {

    @Test
    public void testPrimeAndNonPositiveEdgeCases() {
        ComputeWorkerAPI worker = new ComputeWorkerImplementation();

        ComputeResponse zeroResponse = worker.computeFactors(() -> 0);
        Assertions.assertEquals(List.of(), zeroResponse.getFactors());

        ComputeResponse negativeResponse = worker.computeFactors(() -> -12);
        Assertions.assertEquals(List.of(), negativeResponse.getFactors());

        ComputeResponse primeResponse = worker.computeFactors(() -> 13);
        Assertions.assertEquals(List.of(13), primeResponse.getFactors());

        ComputeResponse powerOfTwoResponse = worker.computeFactors(() -> 16);
        Assertions.assertEquals(List.of(2, 2, 2, 2), powerOfTwoResponse.getFactors());
    }
}