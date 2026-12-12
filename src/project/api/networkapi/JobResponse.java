package project.api.networkapi;

public interface JobResponse {
    default boolean isSuccess() {
        return true;
    }

    default String getMessage() {
        return "";
    }

    static JobResponse success(String message) {
        return new JobResponse() {
            @Override
            public boolean isSuccess() {
                return true;
            }

            @Override
            public String getMessage() {
                return message;
            }
        };
    }

    static JobResponse failure(String message) {
        return new JobResponse() {
            @Override
            public boolean isSuccess() {
                return false;
            }

            @Override
            public String getMessage() {
                return message;
            }
        };
    }
}