package org.eclipse.collections.impl.jmh;

import java.util.concurrent.TimeUnit;

import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(2)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class PrimitiveRemoveIfBenchmark
{
    @Param({"100", "10000", "1000000"})
    public int size;

    @Param({"0", "50", "100"})
    public int removalPercentage;

    private IntArrayList list;
    private int[] values;

    @Setup(Level.Trial)
    public void prepareValues()
    {
        this.values = new int[this.size];

        for (int i = 0; i < this.size; i++)
        {
            this.values[i] = i % 100;
        }
    }

    @Setup(Level.Invocation)
    public void setUp()
    {
        this.list = IntArrayList.wrapCopy(this.values);
    }

    @Benchmark
    public IntArrayList removeIf()
    {
        this.list.removeIf(
                value -> value < this.removalPercentage);
        return this.list;
    }
}