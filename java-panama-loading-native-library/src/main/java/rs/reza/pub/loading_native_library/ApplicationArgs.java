package rs.reza.pub.loading_native_library;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public record ApplicationArgs(
    Optional<Duration> sleep,
    Optional<String> libraryPath,
    Optional<String> methodName
) {
    private static Logger LOGGER = Logging.setupLogger(ApplicationArgs.class);
    
    public static ApplicationArgs empty() {
        return new ApplicationArgs(Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static ApplicationArgs parseArgs(String[] args) {
        if (args.length == 0) return ApplicationArgs.empty();

        var argToValueMap = zip(List.of(args));

        return new ApplicationArgs(
            getOneOf(argToValueMap, "-s", "--sleep")
                .map(v -> {
                    return Duration.ofSeconds(
                        tryParseArg(v, Long::parseLong, "expected a duration to be provided after -s / --sleep")
                    );
                }),
            getOneOf(argToValueMap, "-l", "--lib").map(v -> {
                return tryParseArg(v, Function.identity(), "expected a shared library path after -l / --lib");
            }),
            getOneOf(argToValueMap, "-f", "--function").map( v -> {
                return tryParseArg(v, Function.identity(), "expected a function name to be provided after -f / --function");
            })
        );
    }

    private static <T> Map<T, T> zip(List<T> list) {
        return IntStream.range(0, list.size() - 1)
            .mapToObj(i -> Map.entry(list.get(i), list.get(i + 1)))
            .collect(
                Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)
            );
    }

    private static <K,V > Optional<V> getOneOf(Map<K, V> map,  K... keys) {
       for (K k : keys) {
          if(map.containsKey(k)) {
              return Optional.of(map.get(k));
          }
       }

       return Optional.empty();
    }
    
    private static <T, U> U tryParseArg(T arg,  Function<T, U> f, String message) {
        try {
            return f.apply(arg);
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, message, ex);
            throw ex;
        }
    }
}
