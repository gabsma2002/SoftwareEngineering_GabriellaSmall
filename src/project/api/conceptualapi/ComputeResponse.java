package project.api.conceptualapi;

import java.util.Collections;
import java.util.List;

public class ComputeResponse {
    private final List<Integer> factors;

    public ComputeResponse(List<Integer> factors) {
        this.factors = factors == null ? Collections.emptyList() : Collections.unmodifiableList(factors);
    }

    public List<Integer> getFactors() {
        return factors;
    }
}