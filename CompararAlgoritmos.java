import java.util.*;

public class CompararAlgoritmos {

    static final int INF = 999999;

    public static void main(String[] args) {

        System.out.printf("%-4s | %-10s | %-20s | %-20s | %-20s | %-20s\n",
                "n", "Caso", "Bruta (ns)", "Floyd (ns)", "Dijkstra (ns)", "Branch&Bound (ns)");
        System.out.println("--------------------------------------------------------------------------------------------------------");

        for (int n = 4; n <= 9; n++) {
            int rep = 8;

            executarTeste(n, "Melhor", rep, gerarMelhorCaso(n));
            executarTeste(n, "Medio",  rep, gerarCasoMedio(n));
            executarTeste(n, "Pior",   rep, gerarPiorCaso(n));
        }
    }

    static void executarTeste(int n, String caso, int repeticoes, int[][] g) {

        int origem = 0;
        int destino = n - 1;

        long ini1 = System.nanoTime();
        for (int i = 0; i < repeticoes; i++)
            menorCaminhoBruto(g, origem, destino);
        long tempoBruta = System.nanoTime() - ini1;

        long ini2 = System.nanoTime();
        for (int i = 0; i < repeticoes; i++)
            floydWarshall(g);
        long tempoFloyd = System.nanoTime() - ini2;

        long ini3 = System.nanoTime();
        for (int i = 0; i < repeticoes; i++)
            dijkstra(g, origem, destino);
        long tempoDijkstra = System.nanoTime() - ini3;

        long ini4 = System.nanoTime();
        for (int i = 0; i < repeticoes; i++)
            branchAndBound(g, origem, destino);
        long tempoBB = System.nanoTime() - ini4;

        System.out.printf("%-4d | %-10s | %-20d | %-20d | %-20d | %-20d\n",
                n, caso, tempoBruta, tempoFloyd, tempoDijkstra, tempoBB);
    }

    // ------------------- GERAÇÃO DE GRAFOS -------------------

    static int[][] gerarMelhorCaso(int n) {
        int[][] g = new int[n][n];
        for (int[] l : g) Arrays.fill(l, INF);

        for (int i = 0; i < n - 1; i++)
            g[i][i + 1] = 1;

        return g;
    }

    static int[][] gerarCasoMedio(int n) {
        Random r = new Random();
        int[][] g = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                g[i][j] = (i == j ? 0 : r.nextInt(9) + 1);
        return g;
    }

    static int[][] gerarPiorCaso(int n) {
        return gerarCasoMedio(n);
    }

    // ------------------- FORÇA BRUTA -------------------

    static int menorCaminhoBruto(int[][] g, int origem, int destino) {

        int n = g.length;
        List<Integer> vertices = new ArrayList<>();
        for (int i = 1; i < n - 1; i++)
            vertices.add(i);

        List<List<Integer>> perms = gerarPermutacoes(vertices);

        int menor = INF;

        for (List<Integer> perm : perms) {
            int custo = 0;
            int atual = origem;

            for (int v : perm) {
                custo += g[atual][v];
                atual = v;
            }

            custo += g[atual][destino];
            menor = Math.min(menor, custo);
        }

        return menor;
    }

    static List<List<Integer>> gerarPermutacoes(List<Integer> arr) {
        List<List<Integer>> res = new ArrayList<>();
        permutar(arr, 0, res);
        return res;
    }

    static void permutar(List<Integer> arr, int idx, List<List<Integer>> res) {
        if (idx == arr.size()) {
            res.add(new ArrayList<>(arr));
            return;
        }
        for (int i = idx; i < arr.size(); i++) {
            Collections.swap(arr, idx, i);
            permutar(arr, idx + 1, res);
            Collections.swap(arr, idx, i);
        }
    }

    // ------------------- FLOYD -------------------

    static int[][] floydWarshall(int[][] g) {
        int n = g.length;
        int[][] d = new int[n][n];

        for (int i = 0; i < n; i++)
            d[i] = Arrays.copyOf(g[i], n);

        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);

        return d;
    }

    // ------------------- DIJKSTRA -------------------

    static int dijkstra(int[][] g, int origem, int destino) {
        int n = g.length;
        int[] dist = new int[n];
        boolean[] visitado = new boolean[n];

        Arrays.fill(dist, INF);
        dist[origem] = 0;

        for (int r = 0; r < n - 1; r++) {

            int u = -1;
            int menor = INF;

            for (int i = 0; i < n; i++)
                if (!visitado[i] && dist[i] < menor) {
                    menor = dist[i];
                    u = i;
                }

            visitado[u] = true;

            for (int v = 0; v < n; v++)
                if (g[u][v] > 0 && dist[u] + g[u][v] < dist[v])
                    dist[v] = dist[u] + g[u][v];
        }

        return dist[destino];
    }

    // ------------------- BRANCH & BOUND -------------------

    static int melhorBB;

    static int branchAndBound(int[][] g, int origem, int destino) {
        boolean[] visitado = new boolean[g.length];
        melhorBB = INF;
        bb(g, origem, destino, visitado, 0);
        return melhorBB;
    }

    static void bb(int[][] g, int atual, int destino, boolean[] visitado, int custo) {
        if (custo >= melhorBB) return;

        if (atual == destino) {
            melhorBB = Math.min(melhorBB, custo);
            return;
        }

        visitado[atual] = true;

        for (int i = 0; i < g.length; i++)
            if (g[atual][i] > 0 && !visitado[i])
                bb(g, i, destino, visitado, custo + g[atual][i]);

        visitado[atual] = false;
    }
}
