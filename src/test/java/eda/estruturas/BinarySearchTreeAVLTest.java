package eda.estruturas;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Testes da AVL sem dependências externas: rode com main.
 * Usa reflexão só para inspecionar a estrutura interna (raiz, filhos, pais, alturas).
 */
public class BinarySearchTreeAVLTest {

    private static int passou = 0;
    private static int falhou = 0;


    private static Object get(Object o, String campo) throws Exception {
        Field f = o.getClass().getDeclaredField(campo);
        f.setAccessible(true);
        return f.get(o);
    }

    private static Object raiz(BinarySearchTreeAVL t) throws Exception {
        return get(t, "root");
    }

    private static int valor(Object n) throws Exception {
        return (int) get(n, "v");
    }

    /** Retorna a altura real do nó, lançando erro se algum invariante quebrar. */
    private static int verifica(Object n, Object paiEsperado, long min, long max) throws Exception {
        if (n == null) return -1;
        int v = valor(n);
        if (v <= min || v >= max) throw new AssertionError("Ordem BST violada em " + v);
        if (get(n, "parent") != paiEsperado) throw new AssertionError("Parent errado em " + v);

        int hl = verifica(get(n, "left"), n, min, v);
        int hr = verifica(get(n, "right"), n, v, max);

        if (Math.abs(hl - hr) > 1) throw new AssertionError("Desbalanceado em " + v);
        int real = 1 + Math.max(hl, hr);
        if ((int) get(n, "h") != real) throw new AssertionError("Altura armazenada errada em " + v);
        return real;
    }

    private static void valida(BinarySearchTreeAVL t) throws Exception {
        verifica(raiz(t), null, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static BinarySearchTreeAVL arvore(int... valores) {
        BinarySearchTreeAVL t = new BinarySearchTreeAVL();
        for (int v : valores) t.add(v);
        return t;
    }

    private static void igual(Object esperado, Object obtido, String msg) {
        if (!esperado.equals(obtido))
            throw new AssertionError(msg + " (esperado " + esperado + ", obtido " + obtido + ")");
    }

    // ---------- testes ----------
    static void arvoreVazia() throws Exception {
        BinarySearchTreeAVL t = new BinarySearchTreeAVL();
        igual(0, t.size(), "size");
        igual(-1, t.altura(), "altura");
    }

    static void umElemento() throws Exception {
        BinarySearchTreeAVL t = arvore(10);
        igual(1, t.size(), "size");
        igual(0, t.altura(), "altura");
        valida(t);
    }

    static void casoRR() throws Exception {
        BinarySearchTreeAVL t = arvore(1, 2, 3);
        igual(2, valor(raiz(t)), "raiz");
        igual(1, t.altura(), "altura");
        valida(t);
    }

    static void casoLL() throws Exception {
        BinarySearchTreeAVL t = arvore(3, 2, 1);
        igual(2, valor(raiz(t)), "raiz");
        igual(1, t.altura(), "altura");
        valida(t);
    }

    static void casoLR() throws Exception {
        BinarySearchTreeAVL t = arvore(3, 1, 2);
        igual(2, valor(raiz(t)), "raiz");
        igual(1, t.altura(), "altura");
        valida(t);
    }

    static void casoRL() throws Exception {
        BinarySearchTreeAVL t = arvore(1, 3, 2);
        igual(2, valor(raiz(t)), "raiz");
        igual(1, t.altura(), "altura");
        valida(t);
    }

    static void rotacaoEmSubarvore() throws Exception {
        // o desbalanceamento acontece abaixo da raiz (x não é a raiz)
        BinarySearchTreeAVL t = arvore(50, 30, 70, 20, 40, 60, 80, 10, 5);
        igual(50, valor(raiz(t)), "raiz não deve mudar");
        valida(t);
        t = arvore(50, 30, 70, 20, 40, 60, 80, 90, 100);
        igual(50, valor(raiz(t)), "raiz não deve mudar");
        valida(t);
    }

    static void duplicadosSaoIgnorados() throws Exception {
        BinarySearchTreeAVL t = arvore(5, 3, 7, 5, 3, 7, 5);
        igual(3, t.size(), "size");
        valida(t);
    }

    static void sequenciaCrescente() throws Exception {
        BinarySearchTreeAVL t = new BinarySearchTreeAVL();
        for (int i = 1; i <= 1000; i++) {
            t.add(i);
            valida(t);
        }
        igual(1000, t.size(), "size");
        // altura máxima de uma AVL com n nós: 1.44 * log2(n+2)
        int limite = (int) Math.floor(1.44 * Math.log(1002) / Math.log(2));
        if (t.altura() > limite) throw new AssertionError("Altura " + t.altura() + " > " + limite);
        if (t.altura() < 9) throw new AssertionError("Altura impossivelmente baixa: " + t.altura());
    }

    static void sequenciaDecrescente() throws Exception {
        BinarySearchTreeAVL t = new BinarySearchTreeAVL();
        for (int i = 1000; i >= 1; i--) {
            t.add(i);
            valida(t);
        }
        igual(1000, t.size(), "size");
    }

    static void sequenciaZigueZague() throws Exception {
        BinarySearchTreeAVL t = new BinarySearchTreeAVL();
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
            BinarySearchTreeAVL t = new BinarySearchTreeAVL();
            for (int n : nums) {
                t.add(n);
                valida(t);
            }
            igual(300, t.size(), "size");
        }
    }

    static void aleatorioComDuplicadosENegativos() throws Exception {
        Random rnd = new Random(7);
        BinarySearchTreeAVL t = new BinarySearchTreeAVL();
        java.util.Set<Integer> unicos = new java.util.HashSet<>();
        for (int i = 0; i < 2000; i++) {
            int v = rnd.nextInt(1000) - 500;
            t.add(v);
            unicos.add(v);
            valida(t);
        }
        igual(unicos.size(), t.size(), "size");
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
        roda("arvoreVazia", BinarySearchTreeAVLTest::arvoreVazia);
        roda("umElemento", BinarySearchTreeAVLTest::umElemento);
        roda("casoRR (1,2,3)", BinarySearchTreeAVLTest::casoRR);
        roda("casoLL (3,2,1)", BinarySearchTreeAVLTest::casoLL);
        roda("casoLR (3,1,2)", BinarySearchTreeAVLTest::casoLR);
        roda("casoRL (1,3,2)", BinarySearchTreeAVLTest::casoRL);
        roda("rotacaoEmSubarvore", BinarySearchTreeAVLTest::rotacaoEmSubarvore);
        roda("duplicadosSaoIgnorados", BinarySearchTreeAVLTest::duplicadosSaoIgnorados);
        roda("sequenciaCrescente 1..1000", BinarySearchTreeAVLTest::sequenciaCrescente);
        roda("sequenciaDecrescente 1000..1", BinarySearchTreeAVLTest::sequenciaDecrescente);
        roda("sequenciaZigueZague", BinarySearchTreeAVLTest::sequenciaZigueZague);
        roda("aleatorio (50 x 300)", BinarySearchTreeAVLTest::aleatorio);
        roda("aleatorioComDuplicadosENegativos", BinarySearchTreeAVLTest::aleatorioComDuplicadosENegativos);

        System.out.println("\n" + passou + " passaram, " + falhou + " falharam");
        if (falhou > 0) System.exit(1);
    }
}