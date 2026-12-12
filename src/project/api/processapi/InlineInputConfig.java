package project.api.processapi;

import java.util.List;

public class InlineInputConfig implements InputConfig {
    private final List<Integer> numbers;

    public InlineInputConfig(List<Integer> numbers) {
        this.numbers = numbers == null ? List.of() : List.copyOf(numbers);
    }

    public List<Integer> getNumbers() {
        return numbers;
    }
}