package org.apache.commons.lang3.pbt;

import static org.quicktheories.generators.SourceDSL.booleans;
import static org.quicktheories.generators.SourceDSL.integers;

import org.apache.commons.lang3.math.Fraction;
import org.quicktheories.QuickTheory;
import org.quicktheories.core.Gen;

/** Configuração comum: semente e número de exemplos vêm de -Dpbt.seed e -Dpbt.tries. */
final class Pbt {
    private Pbt() { }

    static QuickTheory qt() {
        return QuickTheory.qt()
                .withFixedSeed(Long.getLong("pbt.seed", 0L))
                .withExamples(Integer.getInteger("pbt.tries", 1000));
    }

    /** Inteiro em [-lim, lim], com viés para os extremos e para zero (geradores do QuickTheories). */
    static Gen<Integer> inteiro(final int lim) {
        return integers().between(-lim, lim);
    }

    static Gen<Integer> naoZero(final int lim) {
        return integers().between(1, lim).zip(booleans().all(), (v, neg) -> neg ? -v : v);
    }

    static Gen<Fraction> fracao(final int lim) {
        return inteiro(lim).zip(naoZero(lim), Fraction::getFraction);
    }
}
