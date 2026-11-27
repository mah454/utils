package ir.moke.utils;

@FunctionalInterface
public interface RetryFunction<T> {
    T execute() throws Exception;
}
