package eda.estruturas;

public class BinarySearchTreeRB {
    private Node root;
    private int tamanho;

    public int size() {
        return tamanho;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public boolean contains(int valor) {
        Node atual = root;
        while (atual != null) {
            if (valor == atual.v) {
                return true;
            }
            atual = valor < atual.v ? atual.left : atual.right;
        }
        return false;
    }

    // altura da árvore (árvore vazia = -1, folha = 0)
    public int altura() {
        return altura(root);
    }

    private int altura(Node n) {
        if (n == null) {
            return -1;
        }
        return 1 + Math.max(altura(n.left), altura(n.right));
    }

    // nó nulo conta como preto
    private boolean isRed(Node n) {
        return n != null && n.red;
    }

    // retorna -1 se os caminhos tiverem quantidades diferentes de nós pretos
    private int alturaPreta(Node x) {
        if (x == null) {
            return 1;
        }
        int he = alturaPreta(x.left);
        int hd = alturaPreta(x.right);
        if (he == -1 || hd == -1 || he != hd) {
            return -1;
        }
        return isRed(x) ? he : he + 1;
    }

    // altura preta (sem contar o nó nulo); lança exceção se a árvore for inválida
    public int valorAlturaPreta() {
        if (!ehPVValida()) {
            throw new IllegalStateException("A árvore não é uma rubro-negra válida");
        }
        int altura = 0;
        Node x = root;
        while (x != null) {
            if (!isRed(x)) {
                altura++;
            }
            x = x.left;
        }
        return altura;
    }

    private boolean semVermelhoDuplo(Node n) {
        if (n == null) {
            return true;
        }
        if (n.red && (isRed(n.left) || isRed(n.right))) {
            return false;
        }
        return semVermelhoDuplo(n.left) && semVermelhoDuplo(n.right);
    }

    private boolean estruturaValida(Node n, long min, long max) {
        if (n == null) {
            return true;
        }
        if (n.v <= min || n.v >= max) {
            return false;
        }
        if (n.left != null && n.left.parent != n) {
            return false;
        }
        if (n.right != null && n.right.parent != n) {
            return false;
        }
        return estruturaValida(n.left, min, n.v)
                && estruturaValida(n.right, n.v, max);
    }

    public boolean ehPVValida() {
        if (root == null) {
            return true;
        }
        if (root.parent != null || isRed(root)) {
            return false;
        }
        return estruturaValida(root, Long.MIN_VALUE, Long.MAX_VALUE)
                && semVermelhoDuplo(root)
                && alturaPreta(root) != -1;
    }

    // coloca y no lugar de x na ligação com o pai de x
    private void inverteParent(Node y, Node x) {
        y.parent = x.parent;
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.right) {
            x.parent.right = y;
        } else {
            x.parent.left = y;
        }
    }

    private void rotacaoDireita(Node x) {
        Node y = x.left;
        inverteParent(y, x);
        x.left = y.right;
        if (y.right != null) {
            y.right.parent = x;
        }
        y.right = x;
        x.parent = y;
    }

    private void rotacaoEsquerda(Node x) {
        Node y = x.right;
        inverteParent(y, x);
        x.right = y.left;
        if (y.left != null) {
            y.left.parent = x;
        }
        y.left = x;
        x.parent = y;
    }

    private void corrigirInsercao(Node z) {
        while (isRed(z.parent)) {
            Node pai = z.parent;
            Node avo = pai.parent; // nunca é null: pai é vermelho, logo não é a raiz

            if (pai == avo.left) {
                Node tio = avo.right;
                if (isRed(tio)) {
                    pai.red = false;
                    tio.red = false;
                    avo.red = true;
                    z = avo;
                } else {
                    if (z == pai.right) {
                        z = pai;
                        rotacaoEsquerda(z);
                        pai = z.parent;
                    }
                    pai.red = false;
                    avo.red = true;
                    rotacaoDireita(avo);
                }
            } else {
                Node tio = avo.left;
                if (isRed(tio)) {
                    pai.red = false;
                    tio.red = false;
                    avo.red = true;
                    z = avo;
                } else {
                    if (z == pai.left) {
                        z = pai;
                        rotacaoDireita(z);
                        pai = z.parent;
                    }
                    pai.red = false;
                    avo.red = true;
                    rotacaoEsquerda(avo);
                }
            }
        }
        root.red = false;
    }

    public void add(int valor) {
        if (root == null) {
            root = new Node(valor);
            root.red = false;
            tamanho++;
            return;
        }

        Node atual = root;
        Node novo;
        while (true) {
            if (valor == atual.v) {
                return;
            }
            if (valor < atual.v) {
                if (atual.left == null) {
                    novo = new Node(valor);
                    atual.left = novo;
                    novo.parent = atual;
                    break;
                }
                atual = atual.left;
            } else {
                if (atual.right == null) {
                    novo = new Node(valor);
                    atual.right = novo;
                    novo.parent = atual;
                    break;
                }
                atual = atual.right;
            }
        }
        tamanho++;
        corrigirInsercao(novo);
    }

    private static class Node {
        int v;
        boolean red = true;
        Node parent;
        Node left;
        Node right;

        Node(int v) {
            this.v = v;
        }
    }
}