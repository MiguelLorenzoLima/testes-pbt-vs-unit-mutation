package org.apache.commons.lang3.pbt;

import static org.apache.commons.lang3.pbt.Pbt.inteiro;
import static org.apache.commons.lang3.pbt.Pbt.qt;

import org.junit.jupiter.api.Test;

/** Suíte B de Range: mesmos requisitos de RangeTest, expressos como propriedades. */
public class RangePropertiesTest {

    @Test
    public void r1Criacao() {
        qt().forAll(inteiro(100), inteiro(100)).checkAssert(RangeProps::criacao);
    }

    @Test
    public void r2CriacaoComComparador() {
        qt().forAll(inteiro(100), inteiro(100), inteiro(120)).checkAssert(RangeProps::criacaoComComparador);
    }

    @Test
    public void r3Elemento() {
        qt().forAll(inteiro(100), inteiro(100), inteiro(120)).checkAssert(RangeProps::elemento);
    }

    @Test
    public void r4Ajuste() {
        qt().forAll(inteiro(100), inteiro(100), inteiro(120)).checkAssert(RangeProps::ajuste);
    }

    @Test
    public void r5Intervalos() {
        qt().forAll(inteiro(100), inteiro(100), inteiro(100), inteiro(100)).checkAssert(RangeProps::intervalos);
    }

    @Test
    public void r6IgualdadeTextoSerializacao() {
        qt().forAll(inteiro(100), inteiro(100), inteiro(100), inteiro(100))
            .checkAssert(RangeProps::igualdadeTextoSerializacao);
        qt().forAll(inteiro(100), inteiro(100)).checkAssert((a, b) -> RangeProps.igualdadeTextoSerializacao(a, b, b, a));
    }
}
