package org.apache.commons.lang3.pbt;

import static org.apache.commons.lang3.pbt.Pbt.inteiro;
import static org.apache.commons.lang3.pbt.Pbt.qt;
import static org.quicktheories.generators.SourceDSL.integers;
import static org.quicktheories.generators.SourceDSL.lists;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.quicktheories.core.Gen;

/** Suíte B de MutableInt: teste com estado (sequências de ações × modelo) e propriedades de valor. */
public class MutableIntPropertiesTest {

    private static Gen<List<int[]>> acoes(final Gen<Integer> argumento) {
        final Gen<int[]> acao = integers().between(0, 15).zip(argumento, (op, x) -> new int[] {op, x});
        return lists().of(acao).ofSizeBetween(0, 50);
    }

    @Test
    public void r1a4SequenciaDeOperacoes() {
        qt().forAll(inteiro(1000), acoes(inteiro(1000))).checkAssert(MutableIntProps::sequencia);
        qt().forAll(integers().all(), acoes(integers().all())).checkAssert(MutableIntProps::sequencia);
    }

    @Test
    public void r5ValorComparacao() {
        qt().forAll(inteiro(5), inteiro(5)).checkAssert(MutableIntProps::valorComparacao);
        qt().forAll(integers().all(), integers().all()).checkAssert(MutableIntProps::valorComparacao);
    }

    @Test
    public void r6Nulos() {
        qt().forAll(integers().all()).checkAssert(MutableIntProps::nulos);
    }
}
