package org.apache.commons.collections4.pbt;

import static org.quicktheories.generators.SourceDSL.integers;
import static org.quicktheories.generators.SourceDSL.lists;

import java.util.List;

import org.junit.Test;
import org.quicktheories.QuickTheory;
import org.quicktheories.core.Gen;

/** Suíte B de CircularFifoQueue: teste com estado contra modelo, mesmos requisitos de CircularFifoQueueTest. */
public class CircularFifoQueuePropertiesTest {

    private static QuickTheory qt() {
        return QuickTheory.qt()
                .withFixedSeed(Long.getLong("pbt.seed", 0L))
                .withExamples(Integer.getInteger("pbt.tries", 1000));
    }

    private static Gen<List<Integer>> itens(final int max) {
        return lists().of(integers().between(-50, 50)).ofSizeBetween(0, max);
    }

    private static Gen<List<int[]>> acoes() {
        final Gen<int[]> acao = integers().between(0, 9).zip(integers().between(-20, 20), (op, x) -> new int[] {op, x});
        return lists().of(acao).ofSizeBetween(0, 60);
    }

    @Test
    public void r1Construcao() {
        qt().forAll(integers().between(-2, 20), itens(10)).checkAssert(CircularFifoQueueProps::construcao);
    }

    @Test
    public void r2a5SequenciaDeOperacoes() {
        qt().forAll(integers().between(1, 10), acoes()).checkAssert(CircularFifoQueueProps::sequencia);
    }

    @Test
    public void r6Serializacao() {
        qt().forAll(integers().between(1, 10), itens(30)).checkAssert((c, l) -> {
            try {
                CircularFifoQueueProps.serializacao(c, l);
            } catch (final Exception e) {
                throw new AssertionError(e);
            }
        });
    }
}
