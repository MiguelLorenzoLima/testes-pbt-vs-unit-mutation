package org.apache.commons.lang3.pbt;

import static org.apache.commons.lang3.pbt.FractionProps.lanca;
import static org.apache.commons.lang3.pbt.FractionProps.ok;

import java.util.List;

import org.apache.commons.lang3.mutable.MutableInt;

/** Propriedades da classe MutableInt (suíte B): teste com estado contra um modelo (int primitivo). */
public final class MutableIntProps {
    private MutableIntProps() { }

    /**
     * R1–R4 – qualquer sequência de operações produz o mesmo estado e os mesmos retornos que o modelo.
     * Cada ação é um par (código da operação, argumento).
     */
    public static void sequencia(final int inicial, final List<int[]> acoes) {
        final MutableInt m = new MutableInt(inicial);
        int modelo = inicial;
        for (final int[] acao : acoes) {
            final int x = acao[1];
            switch (acao[0]) {
                case 0: m.add(x); modelo += x; break;
                case 1: m.add(Integer.valueOf(x)); modelo += x; break;
                case 2: m.subtract(x); modelo -= x; break;
                case 3: m.subtract(Integer.valueOf(x)); modelo -= x; break;
                case 4: m.increment(); modelo++; break;
                case 5: m.decrement(); modelo--; break;
                case 6: ok(m.getAndAdd(x) == modelo, "getAndAdd retorna anterior"); modelo += x; break;
                case 7: ok(m.getAndAdd(Integer.valueOf(x)) == modelo, "getAndAdd(Number)"); modelo += x; break;
                case 8: modelo += x; ok(m.addAndGet(x) == modelo, "addAndGet retorna novo"); break;
                case 9: modelo += x; ok(m.addAndGet(Integer.valueOf(x)) == modelo, "addAndGet(Number)"); break;
                case 10: ok(m.getAndIncrement() == modelo, "getAndIncrement"); modelo++; break;
                case 11: ok(m.incrementAndGet() == ++modelo, "incrementAndGet"); break;
                case 12: ok(m.getAndDecrement() == modelo, "getAndDecrement"); modelo--; break;
                case 13: ok(m.decrementAndGet() == --modelo, "decrementAndGet"); break;
                case 14: m.setValue(x); modelo = x; break;
                default: m.setValue(Integer.valueOf(x)); modelo = x; break;
            }
            ok(m.intValue() == modelo && m.getValue() == modelo, "estado igual ao modelo");
        }
    }

    /** R5 – conversões, texto, igualdade, hashCode e comparação. */
    public static void valorComparacao(final int a, final int b) {
        final MutableInt ma = new MutableInt(a);
        final MutableInt mb = new MutableInt(b);
        ok(ma.longValue() == a && ma.doubleValue() == a && ma.floatValue() == (float) a, "conversões primitivas");
        ok(ma.toInteger().equals(Integer.valueOf(a)), "toInteger");
        ok(ma.toString().equals(Integer.toString(a)), "toString");
        ok(new MutableInt(Integer.toString(a)).intValue() == a, "construtor String");
        ok(new MutableInt(Integer.valueOf(a)).intValue() == a && new MutableInt().intValue() == 0, "construtores");
        ok(ma.hashCode() == a, "hashCode é o valor");
        ok(ma.equals(mb) == (a == b) && ma.equals(new MutableInt(a)), "equals por valor");
        ok(!ma.equals(Integer.valueOf(a)) && !ma.equals(null), "não igual a Integer nem a null");
        ok(Integer.signum(ma.compareTo(mb)) == Integer.signum(Integer.compare(a, b)), "compareTo");
    }

    /** R6 – argumentos nulos são rejeitados. */
    public static void nulos(final int a) {
        final MutableInt m = new MutableInt(a);
        lanca(NullPointerException.class, () -> new MutableInt((Number) null), "construtor nulo");
        lanca(NullPointerException.class, () -> m.setValue(null), "setValue(null)");
        lanca(NullPointerException.class, () -> m.compareTo(null), "compareTo(null)");
        ok(m.intValue() == a, "estado preservado após falhas");
    }
}
