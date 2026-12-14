package eda.estruturas;

public class BinarySearchTreeAVL {
    private Node root;
    private int tamanho;

    public int size() {
        return tamanho;
    }

    // altura da árvore (árvore vazia = -1)
    public int altura() {
        return h(root);
    }

    // altura armazenada no nó: O(1)
    private int h(Node n) {
        return n == null ? -1 : n.h;
    }

    private void atualizaAltura(Node n) {
        n.h = 1 + Math.max(h(n.left), h(n.right));
    }

    private int balance(Node n) {
        return h(n.left) - h(n.right);
    }

    private void inverteParent(Node x, Node y) {
        y.parent = x.parent;
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.right) {
            x.parent.right = y;
        } else {
            x.parent.left = y;
        }
    }

    private void corrigir(Node x, Node y, Node z) {
        if (y == x.left) {
            if (z == y.left) {
                rotacaoDireita(x);
            } else {
                rotacaoEsquerda(y);
                rotacaoDireita(x);
            }
        } else {
            if (z == y.right) {
                rotacaoEsquerda(x);
            } else {
                rotacaoDireita(y);
                rotacaoEsquerda(x);
            }
        }
    }

    private void rebalancear(Node novo) {
        Node z = novo;
        Node y = z.parent;

        while (y != null) {
            atualizaAltura(y);
            Node x = y.parent;
            if (x != null && Math.abs(balance(x)) > 1) {
                corrigir(x, y, z);
                return;
            }
            z = y;
            y = x;
        }
    }

    private void rotacaoDireita(Node x) {
        Node y = x.left;
        inverteParent(x,y);
        x.left = y.right;
        if (y.right != null) {
            y.right.parent = x;
        }
        y.right = x;
        x.parent = y;

        atualizaAltura(x);
        atualizaAltura(y);
    }

    private void rotacaoEsquerda(Node x) {
        Node y = x.right;
        inverteParent(x,y);
        x.right = y.left;
        if (y.left != null) {
            y.left.parent = x;
        }
        y.left = x;
        x.parent = y;

        atualizaAltura(x);
        atualizaAltura(y);
    }

    public void add(int valor) {
        if (root == null) {
            root = new Node(valor);
            tamanho++;
            return;
        }
        Node atual = root;
        while (true) {
            if (valor == atual.v) {
                return;
            }
            if (valor < atual.v) {
                if (atual.left == null) {
                    atual.left = new Node(valor);
                    atual.left.parent = atual;
                    tamanho++;
                    rebalancear(atual.left);
                    return;
                }
                atual = atual.left;
            } else {
                if (atual.right == null) {
                    atual.right = new Node(valor);
                    atual.right.parent = atual;
                    tamanho++;
                    rebalancear(atual.right);
                    return;
                }
                atual = atual.right;
            }
        }
    }

    private static class Node {
        int v;
        int h;
        Node parent;
        Node left;
        Node right;

        Node(int v) {
            this.v = v;
        }
    }
}