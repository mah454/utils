package ir.moke.utils;

import java.time.Duration;

public class Retryable {

    public static <T> T retry(int maxAttempts, Duration duration, RetryFunction<T> retryFunction) throws Exception {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be greater than zero");
        }

        Exception lastException = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return retryFunction.execute();
            } catch (Exception e) {
                lastException = e;
                if (attempt == maxAttempts) {
                    break;
                }

                try {
                    Thread.sleep(duration.toMillis());
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw interrupted;
                }
            }
        }
        throw lastException;
    }
}
