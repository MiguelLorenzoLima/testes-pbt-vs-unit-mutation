package org.apache.commons.collections4.pbt;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import org.apache.commons.collections4.queue.CircularFifoQueue;

/** Propriedades de CircularFifoQueue (suíte B): teste com estado contra um modelo (ArrayDeque limitado). */
public final class CircularFifoQueueProps {
    private CircularFifoQueueProps() { }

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

    /** R1 – construção: capacidade positiva; coleção de origem define a capacidade; argumentos inválidos rejeitados. */
    public static void construcao(final int capacidade, final List<Integer> origem) {
        if (capacidade <= 0) {
            lanca(IllegalArgumentException.class, () -> new CircularFifoQueue<Integer>(capacidade), "capacidade inválida");
        } else {
            final CircularFifoQueue<Integer> q = new CircularFifoQueue<>(capacidade);
            ok(q.maxSize() == capacidade && q.isEmpty() && !q.isFull(), "fila nova vazia");
        }
        lanca(NullPointerException.class, () -> new CircularFifoQueue<Integer>(null), "coleção nula");
        if (origem.isEmpty()) {
            lanca(IllegalArgumentException.class, () -> new CircularFifoQueue<>(origem), "coleção vazia");
        } else {
            final CircularFifoQueue<Integer> q = new CircularFifoQueue<>(origem);
            ok(q.maxSize() == origem.size() && q.isAtFullCapacity(), "capacidade = tamanho da origem");
            ok(new ArrayList<>(q).equals(origem), "mesma ordem da origem");
        }
        ok(new CircularFifoQueue<Integer>().maxSize() == 32, "capacidade padrão");
    }

    /**
     * R2–R5 – qualquer sequência de operações mantém a fila igual ao modelo: FIFO, descarte do mais antigo
     * quando cheia, acesso por índice, remoção arbitrária e via iterador.
     */
    public static void sequencia(final int capacidade, final List<int[]> acoes) {
        final CircularFifoQueue<Integer> q = new CircularFifoQueue<>(capacidade);
        final Deque<Integer> modelo = new ArrayDeque<>();
        for (final int[] acao : acoes) {
            final int x = acao[1];
            switch (acao[0]) {
                case 0: case 1: case 2:
                    ok(q.add(x), "add retorna true");
                    if (modelo.size() == capacidade) {
                        modelo.removeFirst();
                    }
                    modelo.addLast(x);
                    break;
                case 3:
                    ok(q.offer(x), "offer retorna true");
                    if (modelo.size() == capacidade) {
                        modelo.removeFirst();
                    }
                    modelo.addLast(x);
                    break;
                case 4:
                    ok(eq(q.poll(), modelo.pollFirst()), "poll");
                    break;
                case 5:
                    if (modelo.isEmpty()) {
                        lanca(NoSuchElementException.class, q::remove, "remove em fila vazia");
                        lanca(NoSuchElementException.class, q::element, "element em fila vazia");
                    } else {
                        ok(q.element().equals(modelo.peekFirst()), "element");
                        ok(q.remove().equals(modelo.removeFirst()), "remove");
                    }
                    break;
                case 6:
                    ok(q.remove(Integer.valueOf(x)) == modelo.removeFirstOccurrence(x), "remove(Object)");
                    break;
                case 7:
                    final Iterator<Integer> it = q.iterator();
                    final Iterator<Integer> itm = modelo.iterator();
                    while (it.hasNext()) {
                        final Integer v = it.next();
                        ok(v.equals(itm.next()), "iteração em ordem");
                        if (v % 3 == 0) {
                            it.remove();
                            itm.remove();
                        }
                    }
                    break;
                case 8:
                    lanca(NullPointerException.class, () -> q.add(null), "add(null)");
                    break;
                default:
                    if (x % 4 == 0) {
                        q.clear();
                        modelo.clear();
                    }
                    break;
            }
            verificar(q, modelo, capacidade);
        }
    }

    static boolean eq(final Integer a, final Integer b) {
        return a == null ? b == null : a.equals(b);
    }

    static void verificar(final CircularFifoQueue<Integer> q, final Deque<Integer> modelo, final int capacidade) {
        ok(q.size() == modelo.size() && q.isEmpty() == modelo.isEmpty(), "tamanho");
        ok(q.size() <= capacidade && q.maxSize() == capacidade, "nunca excede a capacidade");
        ok(q.isAtFullCapacity() == (modelo.size() == capacidade) && !q.isFull(), "indicadores de capacidade");
        ok(eq(q.peek(), modelo.peekFirst()), "peek é o mais antigo");
        ok(Arrays.equals(q.toArray(), modelo.toArray()), "conteúdo e ordem");
        final List<Integer> lista = new ArrayList<>(modelo);
        for (int i = 0; i < lista.size(); i++) {
            ok(q.get(i).equals(lista.get(i)), "get(i)");
        }
        lanca(NoSuchElementException.class, () -> q.get(lista.size()), "get fora do intervalo");
        lanca(NoSuchElementException.class, () -> q.get(-1), "get negativo");
    }

    /** R6 – serialização preserva capacidade, conteúdo e ordem, inclusive após uso circular. */
    @SuppressWarnings("unchecked")
    public static void serializacao(final int capacidade, final List<Integer> itens) throws Exception {
        final CircularFifoQueue<Integer> q = new CircularFifoQueue<>(capacidade);
        q.addAll(itens);
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(q);
        }
        final CircularFifoQueue<Integer> copia;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            copia = (CircularFifoQueue<Integer>) in.readObject();
        }
        ok(copia.maxSize() == capacidade && Arrays.equals(copia.toArray(), q.toArray()), "cópia idêntica");
        copia.add(-1);
        q.add(-1);
        ok(Arrays.equals(copia.toArray(), q.toArray()), "cópia continua funcionando como a original");
    }
}
