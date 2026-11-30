package org.apache.commons.lang3.pbt;

import static org.apache.commons.lang3.pbt.Pbt.fracao;
import static org.apache.commons.lang3.pbt.Pbt.inteiro;
import static org.apache.commons.lang3.pbt.Pbt.qt;
import static org.quicktheories.generators.SourceDSL.integers;

import org.junit.jupiter.api.Test;

/** Suíte B de Fraction: mesmos requisitos de FractionTest, expressos como propriedades. */
public class FractionPropertiesTest {

    @Test
    public void r1Criacao() {
        qt().forAll(inteiro(1000), inteiro(1000)).checkAssert(FractionProps::criacao);
    }

    @Test
    public void r1CriacaoComParteInteira() {
        qt().forAll(inteiro(100), integers().between(0, 1000), integers().between(1, 1000))
            .checkAssert(FractionProps::criacaoComParteInteira);
    }

    @Test
    public void r1FabricaDouble() {
        qt().forAll(inteiro(100), integers().between(1, 100)).checkAssert(FractionProps::fabricaDouble);
    }

    @Test
    public void r2Reducao() {
        qt().forAll(inteiro(1000), Pbt.naoZero(1000)).checkAssert(FractionProps::reducao);
    }

    @Test
    public void r3AdicaoSubtracao() {
        qt().forAll(fracao(1000), fracao(1000)).checkAssert(FractionProps::adicaoSubtracao);
    }

    @Test
    public void r3MultiplicacaoDivisao() {
        qt().forAll(fracao(1000), fracao(1000)).checkAssert(FractionProps::multiplicacaoDivisao);
    }

    @Test
    public void r4NegacaoInversaoAbs() {
        qt().forAll(fracao(1000)).checkAssert(FractionProps::negacaoInversaoAbs);
    }

    @Test
    public void r5Potencia() {
        qt().forAll(fracao(30), integers().between(-4, 4)).checkAssert(FractionProps::potencia);
    }

    @Test
    public void r6ComparacaoIgualdade() {
        qt().forAll(fracao(1000), fracao(1000)).checkAssert(FractionProps::comparacaoIgualdade);
        qt().forAll(fracao(1000)).checkAssert(a -> FractionProps.comparacaoIgualdade(a,
                org.apache.commons.lang3.math.Fraction.getFraction(a.getNumerator(), a.getDenominator())));
    }

    @Test
    public void r7Conversoes() {
        qt().forAll(fracao(1000)).checkAssert(FractionProps::conversoes);
    }

    @Test
    public void r7Texto() {
        qt().forAll(fracao(1000)).checkAssert(FractionProps::textoIdaEVolta);
    }
}
