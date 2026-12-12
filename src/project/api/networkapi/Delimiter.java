package project.api.networkapi;

public interface Delimiter {
    default String getValue() {
        return ",";
    }

    static Delimiter of(String value) {
        String safe = (value == null || value.isEmpty()) ? "," : value;
        return new Delimiter() {
            @Override
            public String getValue() {
                return safe;
            }
        };
    }
}