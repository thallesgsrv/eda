
package eda.estruturas;

public class HeapArray {

    private int[] heap;
    private int tail;

    /*
     * Cria um heap vazio com a capacidade informada.
     *
     * tail representa o índice do último elemento.
     * Quando tail == -1, o heap está vazio.
     */
    public HeapArray(int capacidade) {

        // Evita criar um vetor com capacidade zero.
        this.heap = new int[Math.max(1, capacidade)];

        this.tail = -1;
    }

    /**
     * Verifica se o heap está vazio.
     */
    public boolean isEmpty() {
        return tail == -1;
    }

    /**
     * Retorna a quantidade de elementos armazenados.
     */
    public int size() {
        return tail + 1;
    }

    /**
     * Retorna o maior elemento sem removê-lo.
     */
    public int peek() {

        if (isEmpty()) {
            throw new IllegalStateException("Heap vazio!");
        }

        return heap[0];
    }


    /**
     * Retorna o índice do filho esquerdo.
     *
     * Fórmula: 2 * i + 1
     */
    public int left(int i) {
        return 2 * i + 1;
    }

    /**
     * Retorna o índice do filho direito.
     *
     * Fórmula: 2 * i + 2
     */
    public int right(int i) {
        return 2 * i + 2;
    }

    /**
     * Retorna o índice do pai.
     *
     * Fórmula: (i - 1) / 2
     *
     * Math.floorDiv é utilizado para garantir
     * o arredondamento correto para índices negativos.
     */
    public int parent(int i) {
        return Math.floorDiv(i - 1, 2);
    }


    /**
     * Insere um elemento no Max-Heap.
     *
     * Após inserir, realiza a subida do elemento
     * para manter a propriedade do heap.
     */
    public void add(int n) {

        // Se o vetor estiver cheio, aumenta sua capacidade.
        if (tail == heap.length - 1) {
            resize();
        }

        // Insere o elemento na próxima posição disponível.
        tail++;
        heap[tail] = n;

        // Começa a subida pelo elemento recém-inserido.
        int i = tail;

        /*
         * Enquanto o elemento for maior que seu pai,
         * troca os dois de posição.
         */
        while (i > 0 && heap[parent(i)] < heap[i]) {
            swap(i, parent(i));
            i = parent(i);
        }
    }


    /**
     * Remove e retorna o maior elemento do heap.
     *
     * O maior elemento sempre está na raiz,
     * ou seja, na posição heap[0].
     */
    public int remove() {

        if (isEmpty()) {
            throw new IllegalStateException("Heap vazio!");
        }

        // Guarda o maior elemento.
        int elemento = heap[0];

        // Coloca o último elemento na raiz.
        heap[0] = heap[tail];

        // Reduz o tamanho do heap.
        tail--;

        // Reorganiza o heap a partir da raiz.
        if (!isEmpty()) {
            heapify(0);
        }

        return elemento;
    }


    /**
     * Restaura a propriedade do Max-Heap
     * a partir do índice informado.
     *
     * O maior elemento entre o nó atual e seus filhos
     * deve ficar na posição do nó atual.
     */
    private void heapify(int i) {

        // Índice do maior elemento entre os três.
        int maior = i;

        int esquerda = left(i);
        int direita = right(i);

        // Verifica se o filho esquerdo existe
        // e é maior que o elemento atual.
        if (isValidIndex(esquerda)
                && heap[esquerda] > heap[maior]) {

            maior = esquerda;
        }

        // Verifica se o filho direito existe
        // e é maior que o maior encontrado.
        if (isValidIndex(direita)
                && heap[direita] > heap[maior]) {

            maior = direita;
        }

        /*
         * Se algum filho for maior que o nó atual,
         * realiza a troca e continua o heapify
         * na posição para onde o elemento desceu.
         */
        if (maior != i) {

            swap(i, maior);

            heapify(maior);
        }
    }


    /**
     * Constrói um Max-Heap a partir dos elementos
     * já armazenados no vetor.
     *
     * Começa pelo último nó que possui filhos
     * e percorre até a raiz.
     */
    private void buildHeap() {

        // Último nó interno da árvore.
        int inicio = parent(tail);

        for (int i = inicio; i >= 0; i--) {
            heapify(i);
        }
    }

    /**
     * Verifica se o índice pertence
     * à região ocupada do vetor.
     */
    private boolean isValidIndex(int index) {
        return index >= 0 && index <= tail;
    }

    /**
     * Troca os elementos de duas posições.
     */
    private void swap(int i, int j) {

        int aux = heap[i];

        heap[i] = heap[j];
        heap[j] = aux;
    }

    /**
     * Aumenta a capacidade do vetor.
     *
     * A nova capacidade será o dobro da anterior.
     */
    private void resize() {

        int novaCapacidade = heap.length * 2;

        int[] novoHeap = new int[novaCapacidade];

        // Copia os elementos do vetor antigo.
        System.arraycopy(
                heap,
                0,
                novoHeap,
                0,
                heap.length
        );

        heap = novoHeap;
    }
}
