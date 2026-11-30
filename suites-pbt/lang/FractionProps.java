package org.apache.commons.lang3.pbt;

import org.apache.commons.lang3.math.Fraction;

/** Propriedades da classe Fraction (suíte B). Cada método corresponde a um requisito do catálogo. */
public final class FractionProps {
    private FractionProps() { }

    static void ok(final boolean cond, final String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    static void lanca(final Class<? extends Throwable> tipo, final Runnable r, final String msg) {
        try {
            r.run();
        } catch (final Throwable t) {
            ok(tipo.isInstance(t), msg + " (lançou " + t + ")");
            return;
        }
        throw new AssertionError(msg + " (nenhuma exceção)");
    }

    static int mdc(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            final int t = a % b;
            a = b;
            b = t;
        }
        return a;
    }

    /** R1 – criação e normalização: denominador positivo e valor preservado; denominador zero é rejeitado. */
    public static void criacao(final int n, final int d) {
        if (d == 0) {
            lanca(ArithmeticException.class, () -> Fraction.getFraction(n, d), "denominador zero");
            return;
        }
        final Fraction f = Fraction.getFraction(n, d);
        ok(f.getDenominator() > 0, "denominador deve ser positivo");
        ok(f.doubleValue() == (double) n / d, "valor preservado");
        ok((long) f.getNumerator() * d == (long) n * f.getDenominator(), "mesma razão");
    }

    /** R1 – criação com parte inteira (whole n/d). */
    public static void criacaoComParteInteira(final int w, final int n, final int d) {
        final Fraction f = Fraction.getFraction(w, n, d);
        final Fraction esperado = Fraction.getFraction(w * d + (w < 0 ? -n : n), d);
        ok(f.compareTo(esperado) == 0, "whole n/d = (w*d ± n)/d");
    }

    /** R2 – redução: idempotente, irredutível, mesmo valor e igual à fábrica reduzida. */
    public static void reducao(final int n, final int d) {
        final Fraction f = Fraction.getFraction(n, d);
        final Fraction r = f.reduce();
        ok(r.reduce().equals(r), "reduce idempotente");
        ok(r.compareTo(f) == 0, "reduce preserva o valor");
        ok(n == 0 ? r.getDenominator() == 1 : mdc(r.getNumerator(), r.getDenominator()) == 1, "irredutível");
        ok(Fraction.getReducedFraction(n, d).equals(r), "getReducedFraction == reduce");
    }

    /** R3 – adição e subtração. */
    public static void adicaoSubtracao(final Fraction a, final Fraction b) {
        ok(a.add(b).equals(b.add(a)), "adição comutativa");
        ok(a.add(b).subtract(b).compareTo(a) == 0, "subtração desfaz adição");
        ok(a.add(Fraction.ZERO).compareTo(a) == 0, "zero é neutro");
        ok(Math.abs(a.add(b).doubleValue() - (a.doubleValue() + b.doubleValue())) < 1e-9, "valor da soma");
        ok(Math.abs(a.subtract(b).doubleValue() - (a.doubleValue() - b.doubleValue())) < 1e-9, "valor da diferença");
    }

    /** R3 – multiplicação e divisão. */
    public static void multiplicacaoDivisao(final Fraction a, final Fraction b) {
        ok(a.multiplyBy(b).equals(b.multiplyBy(a)), "multiplicação comutativa");
        ok(a.multiplyBy(Fraction.ONE).compareTo(a) == 0, "um é neutro");
        ok(Math.abs(a.multiplyBy(b).doubleValue() - a.doubleValue() * b.doubleValue()) < 1e-9, "valor do produto");
        if (b.getNumerator() == 0) {
            lanca(ArithmeticException.class, () -> a.divideBy(b), "divisão por zero");
        } else {
            ok(a.multiplyBy(b).divideBy(b).compareTo(a) == 0, "divisão desfaz multiplicação");
        }
    }

    /** R4 – negação, inversão e valor absoluto. */
    public static void negacaoInversaoAbs(final Fraction a) {
        ok(a.negate().negate().equals(a), "dupla negação");
        ok(a.add(a.negate()).compareTo(Fraction.ZERO) == 0, "a + (-a) = 0");
        final Fraction abs = a.abs();
        ok(abs.compareTo(Fraction.ZERO) >= 0, "abs não negativo");
        ok(abs.equals(a) || abs.equals(a.negate()), "abs é a ou -a");
        if (a.getNumerator() == 0) {
            lanca(ArithmeticException.class, a::invert, "inverter zero");
        } else {
            ok(a.invert().invert().compareTo(a) == 0, "dupla inversão");
            ok(a.invert().getDenominator() > 0, "inversa normalizada");
            ok(a.multiplyBy(a.invert()).compareTo(Fraction.ONE) == 0, "a * 1/a = 1");
        }
    }

    /** R5 – potência inteira (inclusive negativa). */
    public static void potencia(final Fraction a, final int k) {
        if (a.getNumerator() == 0 && k < 0) {
            lanca(ArithmeticException.class, () -> a.pow(k), "zero elevado a negativo");
            return;
        }
        final Fraction p = a.pow(k);
        final double esperado = Math.pow(a.doubleValue(), k);
        ok(Math.abs(p.doubleValue() - esperado) <= 1e-9 * Math.max(1.0, Math.abs(esperado)), "valor da potência");
        ok(k == 0 ? p.equals(Fraction.ONE) : true, "a^0 = 1");
    }

    /** R6 – comparação, igualdade e hashCode. */
    public static void comparacaoIgualdade(final Fraction a, final Fraction b) {
        ok(Integer.signum(a.compareTo(b)) == Integer.signum(Double.compare(a.doubleValue(), b.doubleValue())), "ordem coerente com o valor");
        ok(Integer.signum(a.compareTo(b)) == -Integer.signum(b.compareTo(a)), "comparação antissimétrica");
        ok(a.compareTo(a) == 0 && a.equals(a), "reflexividade");
        ok(a.equals(b) == b.equals(a), "igualdade simétrica");
        if (a.equals(b)) {
            ok(a.hashCode() == b.hashCode(), "iguais têm mesmo hashCode");
        }
        final Fraction copia = Fraction.getFraction(a.getNumerator(), a.getDenominator());
        ok(copia.equals(a) && copia.hashCode() == a.hashCode(), "cópia igual");
        ok(!a.equals(null) && !a.equals(a.toString()), "diferente de null e de outro tipo");
    }

    /** R7 – conversões numéricas e partes própria/inteira. */
    public static void conversoes(final Fraction a) {
        ok(a.intValue() == a.getNumerator() / a.getDenominator(), "intValue trunca");
        ok(a.longValue() == a.getNumerator() / a.getDenominator(), "longValue trunca");
        ok(Math.abs(a.floatValue() - (float) a.doubleValue()) <= Math.ulp((float) a.doubleValue()), "floatValue");
        final int sinal = a.getNumerator() < 0 ? -1 : 1;
        ok(a.getProperNumerator() >= 0, "numerador próprio não negativo");
        ok(a.getProperWhole() * a.getDenominator() + sinal * a.getProperNumerator() == a.getNumerator(), "whole*d + num próprio = num");
    }

    /** R7 – representação textual e leitura (round-trip). */
    public static void textoIdaEVolta(final Fraction a) {
        ok(a.toString().equals(a.getNumerator() + "/" + a.getDenominator()), "formato n/d");
        ok(Fraction.getFraction(a.toString()).equals(a), "parse(toString) = a");
        ok(Fraction.getFraction(a.toProperString()).compareTo(a) == 0, "parse(toProperString) tem o mesmo valor");
        lanca(NullPointerException.class, () -> Fraction.getFraction((String) null), "string nula");
    }

    /** R1 – fábrica a partir de double recupera frações de denominador pequeno. */
    public static void fabricaDouble(final int n, final int d) {
        final Fraction esperado = Fraction.getReducedFraction(n, d);
        ok(Fraction.getFraction((double) n / d).equals(esperado), "getFraction(double) recupera n/d");
        ok(Fraction.getFraction(Double.toString((double) n / d)).equals(esperado), "getFraction(String decimal) recupera n/d");
    }
}
