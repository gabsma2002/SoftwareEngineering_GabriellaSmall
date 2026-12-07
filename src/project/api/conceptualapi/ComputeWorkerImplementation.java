package project.api.conceptualapi;

import java.util.ArrayList;
import java.util.List;

public class ComputeWorkerImplementation implements ComputeWorkerAPI {

    public ComputeWorkerImplementation() {
    }

    @Override
    public ComputeResponse computeFactors(ComputeRequest request) {
        if (request == null || request.getNumber() <= 1) {
            return new ComputeResponse(List.of());
        }

        List<Integer> primeFactors = calculatePrimeFactors(request.getNumber());
        return new ComputeResponse(primeFactors);
    }

    private List<Integer> calculatePrimeFactors(int targetNumber) {
        List<Integer> factors = new ArrayList<>();
        int remainingValue = targetNumber;

        remainingValue = extractFactor(remainingValue, 2, factors);

        for (int candidateDivisor = 3; candidateDivisor * candidateDivisor <= remainingValue; candidateDivisor += 2) {
            remainingValue = extractFactor(remainingValue, candidateDivisor, factors);
        }

        if (remainingValue > 1) {
            factors.add(remainingValue);
        }

        return factors;
    }

    private int extractFactor(int value, int divisor, List<Integer> factors) {
        int current = value;
        while (current % divisor == 0) {
            factors.add(divisor);
            current /= divisor;
        }
        return current;
    }
}