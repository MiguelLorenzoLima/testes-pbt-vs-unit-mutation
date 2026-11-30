package org.apache.commons.lang3.pbt;

import static org.apache.commons.lang3.pbt.FractionProps.lanca;
import static org.apache.commons.lang3.pbt.FractionProps.ok;

import java.util.Comparator;

import org.apache.commons.lang3.Range;
import org.apache.commons.lang3.SerializationUtils;

/** Propriedades da classe Range (suíte B). */
public final class RangeProps {
    private RangeProps() { }

    /** R1 – criação: limites ordenados independentemente da ordem dos argumentos; nulos rejeitados. */
    public static void criacao(final int a, final int b) {
        final Range<Integer> r = Range.of(a, b);
        ok(r.getMinimum() == Math.min(a, b) && r.getMaximum() == Math.max(a, b), "mínimo e máximo");
        ok(r.equals(Range.of(b, a)) && r.hashCode() == Range.of(b, a).hashCode(), "ordem dos argumentos irrelevante");
        ok(r.isNaturalOrdering(), "ordem natural");
        lanca(NullPointerException.class, () -> Range.of(null, b), "limite nulo");
        lanca(NullPointerException.class, () -> Range.of(a, null), "limite nulo");
    }

    /** R2 – criação com comparador: a ordem do comparador define mínimo e máximo. */
    public static void criacaoComComparador(final int a, final int b, final int x) {
        final Comparator<Integer> inverso = Comparator.reverseOrder();
        final Range<Integer> r = Range.of(a, b, inverso);
        ok(r.getMinimum() == Math.max(a, b) && r.getMaximum() == Math.min(a, b), "mínimo segundo o comparador");
        ok(r.contains(x) == (Math.min(a, b) <= x && x <= Math.max(a, b)), "pertinência sob comparador");
        ok(!r.isNaturalOrdering() && r.getComparator() == inverso, "comparador preservado");
    }

    /** R3 – relação elemento × intervalo. */
    public static void elemento(final int a, final int b, final int x) {
        final Range<Integer> r = Range.of(a, b);
        final int min = Math.min(a, b);
        final int max = Math.max(a, b);
        ok(r.contains(x) == (min <= x && x <= max), "contains");
        ok(r.isBefore(x) == (max < x), "isBefore");
        ok(r.isAfter(x) == (min > x), "isAfter");
        ok(r.isStartedBy(x) == (x == min), "isStartedBy");
        ok(r.isEndedBy(x) == (x == max), "isEndedBy");
        ok(r.elementCompareTo(x) == (x < min ? -1 : x > max ? 1 : 0), "elementCompareTo");
        ok(!r.contains(null) && !r.isAfter(null) && !r.isBefore(null), "null nunca pertence");
        lanca(NullPointerException.class, () -> r.elementCompareTo(null), "elementCompareTo(null)");
    }

    /** R4 – fit: resultado sempre no intervalo, identidade para elementos contidos, idempotente. */
    public static void ajuste(final int a, final int b, final int x) {
        final Range<Integer> r = Range.of(a, b);
        final int f = r.fit(x);
        ok(r.contains(f), "resultado contido");
        ok(!r.contains(x) || f == x, "identidade para contidos");
        ok(r.fit(f) == f, "idempotente");
        ok(x >= Math.min(a, b) || f == Math.min(a, b), "abaixo vai para o mínimo");
        ok(x <= Math.max(a, b) || f == Math.max(a, b), "acima vai para o máximo");
        lanca(NullPointerException.class, () -> r.fit(null), "fit(null)");
    }

    /** R5 – relações entre intervalos e interseção. */
    public static void intervalos(final int a, final int b, final int c, final int d) {
        final Range<Integer> r1 = Range.of(a, b);
        final Range<Integer> r2 = Range.of(c, d);
        final int lo = Math.max(r1.getMinimum(), r2.getMinimum());
        final int hi = Math.min(r1.getMaximum(), r2.getMaximum());
        final boolean sobrepoe = lo <= hi;
        ok(r1.isOverlappedBy(r2) == sobrepoe && r2.isOverlappedBy(r1) == sobrepoe, "sobreposição simétrica");
        ok(r1.containsRange(r2) == (r1.getMinimum() <= r2.getMinimum() && r2.getMaximum() <= r1.getMaximum()), "containsRange");
        ok(r1.isAfterRange(r2) == (r1.getMinimum() > r2.getMaximum()), "isAfterRange");
        ok(r1.isBeforeRange(r2) == (r1.getMaximum() < r2.getMinimum()), "isBeforeRange");
        ok(!r1.containsRange(null) && !r1.isOverlappedBy(null) && !r1.isAfterRange(null) && !r1.isBeforeRange(null), "null em relações");
        if (sobrepoe) {
            ok(r1.intersectionWith(r2).equals(Range.of(lo, hi)), "interseção");
            ok(r1.intersectionWith(r2).equals(r2.intersectionWith(r1)), "interseção comutativa");
        } else {
            lanca(IllegalArgumentException.class, () -> r1.intersectionWith(r2), "interseção vazia");
        }
        ok(r1.intersectionWith(r1) == r1, "interseção consigo mesmo");
    }

    /** R6 – igualdade, hashCode, texto e serialização. */
    public static void igualdadeTextoSerializacao(final int a, final int b, final int c, final int d) {
        final Range<Integer> r1 = Range.of(a, b);
        final Range<Integer> r2 = Range.of(c, d);
        final boolean mesmosLimites = r1.getMinimum().equals(r2.getMinimum()) && r1.getMaximum().equals(r2.getMaximum());
        ok(r1.equals(r2) == mesmosLimites, "equals por limites");
        ok(!mesmosLimites || r1.hashCode() == r2.hashCode(), "hashCode coerente");
        ok(!r1.equals(null) && !r1.equals("x"), "diferente de null e de outro tipo");
        ok(r1.toString().equals("[" + r1.getMinimum() + ".." + r1.getMaximum() + "]"), "toString");
        ok(r1.toString("%1$s-%2$s").equals(r1.getMinimum() + "-" + r1.getMaximum()), "toString(formato)");
        ok(SerializationUtils.roundtrip(r1).equals(r1), "serialização ida e volta");
    }
}
