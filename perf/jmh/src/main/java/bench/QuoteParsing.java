package bench;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations=3, time=1)
@Measurement(iterations=5, time=1)
@Fork(2)
@Threads(1)
public class QuoteParsing {
    @Param({"5", "288", "20000"}) public int size;
    private List<String> rows;
    public record Quote(String symbol, BigDecimal price, Instant timestamp) {}

    @Setup
    public void setup() {
        var input = new ArrayList<String>(size);
        for (int i=0; i<size; i++) {
            input.add((i%2==0 ? "BTC" : "ETH") + "\t" + (100+i) + ".25\t"
                    + Instant.ofEpochSecond(1700000000L+i));
        }
        rows = List.copyOf(input);
        if (!loop().equals(stream()) || !loop().equals(parallel()))
            throw new IllegalStateException("Mismatch");
    }

    private static Quote parse(String row) {
        String[] parts = row.split("\t", -1);
        return new Quote(parts[0], new BigDecimal(parts[1]), Instant.parse(parts[2]));
    }

    @Benchmark public List<Quote> loop() {
        var result = new ArrayList<Quote>(size);
        for (String row : rows) result.add(parse(row));
        return result;
    }

    @Benchmark public List<Quote> stream() {
        return rows.stream().map(QuoteParsing::parse).toList();
    }

    @Benchmark public List<Quote> parallel() {
        return rows.parallelStream().map(QuoteParsing::parse).toList();
    }
}
