package easyride.port;

import java.util.function.Function;
public interface UnitOfWork { <T> T execute(Function<Store, T> work); }
