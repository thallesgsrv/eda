package eda.estruturas;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Testes da árvore preta e vermelha, sem dependências externas: rode com main.
 * Usa reflexão só para inspecionar a estrutura interna.
 */
public class BinarySearchTreeRBTest {

    private static int passou = 0;
    private static int falhou = 0;

    // ---------- reflexão ----------
    private static Object get(Object o, String campo) throws Exception {
        Field f = o.getClass().getDeclaredField(campo);
        f.setAccessible(true);
        return f.get(o);
    }

    private static Object raiz(BinarySearchTreeRB t) throws Exception {
        return get(t, "root");
    }

    private static int valor(Object n) throws Exception {
        return (int) get(n, "v");
    }

    private static boolean vermelho(Object n) throws Exception {
        return n != null && (boolean) get(n, "red");
    }

    // ---------- verificação de invariantes ----------
    /** Retorna a altura preta do nó (nulo = 1), lançando erro se algo quebrar. */
    private static int verifica(Object n, Object paiEsperado, long min, long max) throws Exception {
        if (n == null) return 1;
        int v = valor(n);
        if (v <= min || v >= max) throw new AssertionError("Ordem BST violada em " + v);
        if (get(n, "parent") != paiEsperado) throw new AssertionError("Parent errado em " + v);

        Object esq = get(n, "left");
        Object dir = get(n, "right");

        if (vermelho(n) && (vermelho(esq) || vermelho(dir)))
            throw new AssertionError("Dois vermelhos seguidos em " + v);

        int he = verifica(esq, n, min, v);
        int hd = verifica(dir, n, v, max);
        if (he != hd) throw new AssertionError("Altura preta diferente em " + v);

        return he + (vermelho(n) ? 0 : 1);
    }

    private static void valida(BinarySearchTreeRB t) throws Exception {
        Object r = raiz(t);
        if (vermelho(r)) throw new AssertionError("Raiz vermelha");
        verifica(r, null, Long.MIN_VALUE, Long.MAX_VALUE);

        // altura máxima de uma árvore preta e vermelha: 2 * log2(n + 1)
        int n = t.size();
        if (n > 0) {
            double limite = 2 * Math.log(n + 1) / Math.log(2);
            if (t.altura() + 1 > limite)
                throw new AssertionError("Altura " + t.altura() + " acima do limite " + limite);
        }
    }

    private static BinarySearchTreeRB arvore(int... valores) {
        BinarySearchTreeRB t = new BinarySearchTreeRB();
        for (int v : valores) t.add(v);
        return t;
    }

    private static void igual(Object esperado, Object obtido, String msg) {
        if (!esperado.equals(obtido))
            throw new AssertionError(msg + " (esperado " + esperado + ", obtido " + obtido + ")");
    }

    // ---------- testes ----------
    static void arvoreVazia() throws Exception {
        BinarySearchTreeRB t = new BinarySearchTreeRB();
        igual(0, t.size(), "size");
        igual(-1, t.altura(), "altura");
        igual(true, t.isEmpty(), "isEmpty");
        igual(false, t.contains(1), "contains");
    }

    static void umElemento() throws Exception {
        BinarySearchTreeRB t = arvore(10);
        igual(1, t.size(), "size");
        igual(0, t.altura(), "altura");
        igual(false, vermelho(raiz(t)), "raiz deve ser preta");
        valida(t);
    }

    static void tioVermelhoRecolore() throws Exception {
        // 10 preto; 5 e 15 vermelhos; inserir 1 -> recolore 5 e 15 para preto
        BinarySearchTreeRB t = arvore(10, 5, 15, 1);
        Object r = raiz(t);
        igual(10, valor(r), "raiz");
        igual(false, vermelho(get(r, "left")), "5 deve ficar preto");
        igual(false, vermelho(get(r, "right")), "15 deve ficar preto");
        igual(true, vermelho(get(get(r, "left"), "left")), "1 deve ser vermelho");
        igual(2, t.altura(), "altura");
        valida(t);
    }

    static void casoRR() throws Exception {
        BinarySearchTreeRB t = arvore(1, 2, 3);
        Object r = raiz(t);
        igual(2, valor(r), "raiz");
        igual(true, vermelho(get(r, "left")), "filho esquerdo vermelho");
        igual(true, vermelho(get(r, "right")), "filho direito vermelho");
        valida(t);
    }

    static void casoLL() throws Exception {
        BinarySearchTreeRB t = arvore(3, 2, 1);
        igual(2, valor(raiz(t)), "raiz");
        valida(t);
    }

    static void casoLR() throws Exception {
        BinarySearchTreeRB t = arvore(3, 1, 2);
        igual(2, valor(raiz(t)), "raiz");
        valida(t);
    }

    static void casoRL() throws Exception {
        BinarySearchTreeRB t = arvore(1, 3, 2);
        igual(2, valor(raiz(t)), "raiz");
        valida(t);
    }

    static void contemOsValoresInseridos() throws Exception {
        BinarySearchTreeRB t = arvore(50, 30, 70, 20, 40, 60, 80);
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80}) igual(true, t.contains(v), "contains " + v);
        igual(false, t.contains(10), "contains 10");
        igual(false, t.contains(100), "contains 100");
    }

    static void duplicadosSaoIgnorados() throws Exception {
        BinarySearchTreeRB t = arvore(5, 3, 7, 5, 3, 7, 5);
        igual(3, t.size(), "size");
        valida(t);
    }

    static void sequenciaCrescente() throws Exception {
        BinarySearchTreeRB t = new BinarySearchTreeRB();
        for (int i = 1; i <= 1000; i++) {
            t.add(i);
            valida(t);
        }
        igual(1000, t.size(), "size");
    }

    static void sequenciaDecrescente() throws Exception {
        BinarySearchTreeRB t = new BinarySearchTreeRB();
        for (int i = 1000; i >= 1; i--) {
            t.add(i);
            valida(t);
        }
        igual(1000, t.size(), "size");
    }

    static void sequenciaZigueZague() throws Exception {
        BinarySearchTreeRB t = new BinarySearchTreeRB();
        int lo = 1, hi = 1000;
        while (lo <= hi) {
            t.add(lo++);
            if (lo <= hi) t.add(hi--);
            valida(t);
        }
        igual(1000, t.size(), "size");
    }

    static void aleatorio() throws Exception {
        Random rnd = new Random(42);
        for (int rodada = 0; rodada < 50; rodada++) {
            List<Integer> nums = new ArrayList<>();
            for (int i = 0; i < 300; i++) nums.add(i);
            Collections.shuffle(nums, rnd);
            BinarySearchTreeRB t = new BinarySearchTreeRB();
            for (int n : nums) {
                t.add(n);
                valida(t);
            }
            igual(300, t.size(), "size");
        }
    }

    static void aleatorioComDuplicadosENegativos() throws Exception {
        Random rnd = new Random(7);
        BinarySearchTreeRB t = new BinarySearchTreeRB();
        Set<Integer> unicos = new HashSet<>();
        for (int i = 0; i < 2000; i++) {
            int v = rnd.nextInt(1000) - 500;
            t.add(v);
            unicos.add(v);
            valida(t);
        }
        igual(unicos.size(), t.size(), "size");
        for (int v : unicos) igual(true, t.contains(v), "contains " + v);
    }

    // ---------- runner ----------
    private interface Teste { void run() throws Exception; }

    private static void roda(String nome, Teste t) {
        try {
            t.run();
            passou++;
            System.out.println("OK    " + nome);
        } catch (Throwable e) {
            falhou++;
            System.out.println("FALHA " + nome + " -> " + e);
        }
    }

    public static void main(String[] args) {
        roda("arvoreVazia", BinarySearchTreeRBTest::arvoreVazia);
        roda("umElemento", BinarySearchTreeRBTest::umElemento);
        roda("tioVermelhoRecolore (10,5,15,1)", BinarySearchTreeRBTest::tioVermelhoRecolore);
        roda("casoRR (1,2,3)", BinarySearchTreeRBTest::casoRR);
        roda("casoLL (3,2,1)", BinarySearchTreeRBTest::casoLL);
        roda("casoLR (3,1,2)", BinarySearchTreeRBTest::casoLR);
        roda("casoRL (1,3,2)", BinarySearchTreeRBTest::casoRL);
        roda("contemOsValoresInseridos", BinarySearchTreeRBTest::contemOsValoresInseridos);
        roda("duplicadosSaoIgnorados", BinarySearchTreeRBTest::duplicadosSaoIgnorados);
        roda("sequenciaCrescente 1..1000", BinarySearchTreeRBTest::sequenciaCrescente);
        roda("sequenciaDecrescente 1000..1", BinarySearchTreeRBTest::sequenciaDecrescente);
        roda("sequenciaZigueZague", BinarySearchTreeRBTest::sequenciaZigueZague);
        roda("aleatorio (50 x 300)", BinarySearchTreeRBTest::aleatorio);
        roda("aleatorioComDuplicadosENegativos", BinarySearchTreeRBTest::aleatorioComDuplicadosENegativos);

        System.out.println("\n" + passou + " passaram, " + falhou + " falharam");
        if (falhou > 0) System.exit(1);
    }
}