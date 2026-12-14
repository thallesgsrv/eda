package eda.estruturas;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

public class BinarySearchTree {

    private int tamanho;
    private No root;

    /*
     * Representa um nó da árvore.
     *
     * Cada nó possui:
     * - parent: referência para o pai;
     * - esq: referência para o filho esquerdo;
     * - dir: referência para o filho direito;
     * - v: valor armazenado.
     */
    private static class No {

        No parent;
        No esq;
        No dir;

        int v;

        No(int v) {
            this.v = v;
        }
    }

    /**
     * Verifica se a árvore está vazia.
     */
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Retorna a quantidade de nós da árvore.
     */
    public int size() {
        return tamanho;
    }

    /**
     * Verifica se um valor existe na árvore.
     */
    public boolean contains(int v) {
        return get(v) != null;
    }

    /**
     * Busca um valor na árvore.
     *
     * Retorna o nó encontrado ou null caso não exista.
     */
    private No get(int v) {

        No aux = root;

        while (aux != null) {

            if (v == aux.v) {
                return aux;
            }

            // Se o valor procurado for menor, segue à esquerda.
            else if (v < aux.v) {
                aux = aux.esq;
            }

            // Caso contrário, segue à direita.
            else {
                aux = aux.dir;
            }
        }

        return null;
    }

    /**
     * Percurso em ordem: preenche a lista com os valores em ordem crescente.
     */
    private void inOrder(No node, List<Integer> v) {
        if (node == null) return;
        inOrder(node.esq, v);
        v.add(node.v);
        inOrder(node.dir, v);
    }

    /**
     * Transforma a árvore em um max-heap (pai >= filhos), percorrendo
     * por níveis e atribuindo os valores do maior para o menor.
     *
     * ATENÇÃO: método destrutivo. Depois dele a árvore deixa de ser uma BST,
     * então get, contains, add, remove, min, max e sucessor não funcionam mais
     * corretamente.
     */
    public void heapMax() {
        List<Integer> values = new ArrayList<>();
        inOrder(root, values);

        Deque<No> queue = new LinkedList<>();
        if (root != null) {
            queue.add(root);
        }

        int i = values.size() - 1;
        while (!queue.isEmpty()) {
            No node = queue.poll();

            node.v = values.get(i--);

            if (node.esq != null) {
                queue.add(node.esq);
            }
            if (node.dir != null) {
                queue.add(node.dir);
            }
        }
    }

    /**
     * Insere um novo valor na árvore.
     *
     * Valores repetidos são inseridos à esquerda.
     */
    public void add(int v) {

        // Caso a árvore esteja vazia, o novo nó será a raiz.
        if (isEmpty()) {
            root = new No(v);
            tamanho++;
            return;
        }

        No aux = root;

        while (true) {

            // Valores maiores são inseridos à direita.
            if (v > aux.v) {

                if (aux.dir == null) {

                    No novo = new No(v);

                    aux.dir = novo;
                    novo.parent = aux;

                    tamanho++;
                    return;
                }

                aux = aux.dir;
            }

            // Valores menores ou iguais são inseridos à esquerda.
            else {

                if (aux.esq == null) {

                    No novo = new No(v);

                    aux.esq = novo;
                    novo.parent = aux;

                    tamanho++;
                    return;
                }

                aux = aux.esq;
            }
        }
    }

    /**
     * Retorna o menor nó da árvore.
     */
    private No min() {

        if (isEmpty()) {
            return null;
        }

        return min(root);
    }

    /**
     * Retorna o menor nó de uma subárvore.
     *
     * O menor valor sempre está no caminho mais à esquerda.
     */
    private No min(No node) {

        while (node.esq != null) {
            node = node.esq;
        }

        return node;
    }

    /**
     * Retorna o maior nó da árvore.
     */
    private No max() {

        if (isEmpty()) {
            return null;
        }

        return max(root);
    }

    /**
     * Retorna o maior nó de uma subárvore.
     *
     * O maior valor sempre está no caminho mais à direita.
     */
    private No max(No node) {

        while (node.dir != null) {
            node = node.dir;
        }

        return node;
    }

    /**
     * Retorna o sucessor de um nó.
     *
     * O sucessor é o menor valor maior que o valor atual.
     */
    private No sucessor(No node) {

        if (node == null) {
            return null;
        }

        // Caso 1: possui filho direito.
        // O sucessor será o menor nó da subárvore direita.
        if (node.dir != null) {
            return min(node.dir);
        }

        // Caso 2: não possui filho direito.
        // Precisamos subir até encontrar um ancestral
        // do qual o nó atual esteja na subárvore esquerda.
        No aux = node.parent;

        while (aux != null && node == aux.dir) {

            node = aux;
            aux = aux.parent;
        }

        return aux;
    }

    /**
     * Retorna a altura da árvore.
     *
     * Árvore vazia: altura -1.
     * Nó folha: altura 0.
     */
    public int altura() {
        return altura(root);
    }

    /**
     * Calcula recursivamente a altura de uma subárvore.
     */
    private int altura(No node) {

        if (node == null) {
            return -1;
        }

        int alturaEsq = altura(node.esq);
        int alturaDir = altura(node.dir);

        return 1 + Math.max(alturaEsq, alturaDir);
    }

    /**
     * Substitui o nó u pelo nó v na árvore.
     *
     * Essa operação atualiza:
     * - a referência do pai de u;
     * - a raiz, caso u seja a raiz;
     * - o pai de v.
     */
    private void transplant(No u, No v) {

        // Se u não possui pai, então u é a raiz.
        if (u.parent == null) {
            root = v;
        }

        // Se u é filho esquerdo, substitui o filho esquerdo.
        else if (u == u.parent.esq) {
            u.parent.esq = v;
        }

        // Caso contrário, substitui o filho direito.
        else {
            u.parent.dir = v;
        }

        // Atualiza o pai do nó substituto.
        if (v != null) {
            v.parent = u.parent;
        }
    }

    /**
     * Remove um valor da árvore.
     *
     * Retorna true se a remoção foi realizada.
     */
    public boolean remove(int v) {
        return remove(get(v));
    }

    /**
     * Remove um nó da árvore.
     *
     * Retorna true se a remoção foi realizada.
     */
    private boolean remove(No node) {

        if (node == null) {
            return false;
        }

        // Caso 1:
        // O nó não possui filho esquerdo.
        //
        // Pode ser uma folha ou possuir somente
        // um filho direito.
        if (node.esq == null) {

            transplant(node, node.dir);
        }

        // Caso 2:
        // O nó não possui filho direito.
        //
        // Nesse caso, possui somente filho esquerdo.
        else if (node.dir == null) {

            transplant(node, node.esq);
        }

        // Caso 3:
        // O nó possui dois filhos.
        else {

            // Encontramos o sucessor do nó.
            // Ele será o menor nó da subárvore direita.
            No sucessor = min(node.dir);

            // Se o sucessor não for filho direto do nó,
            // precisamos retirá-lo de sua posição original.
            if (sucessor.parent != node) {

                transplant(sucessor, sucessor.dir);

                // O sucessor passa a receber
                // a subárvore direita do nó removido.
                sucessor.dir = node.dir;
                sucessor.dir.parent = sucessor;
            }

            // Coloca o sucessor no lugar do nó removido.
            transplant(node, sucessor);

            // O sucessor recebe a subárvore esquerda.
            sucessor.esq = node.esq;
            sucessor.esq.parent = sucessor;
        }

        tamanho--;

        return true;
    }
}