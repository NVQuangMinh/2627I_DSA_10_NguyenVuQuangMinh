public class FloydWarshall {
    final static int INF = 9999, nV = 4;

    void floydWarshall(int graph[][]) {
        int matrix[][] = new int[nV][nV];
        int next[][] = new int[nV][nV];
        int i, j, k;

        for (i = 0; i < nV; i++)
            for (j = 0; j < nV; j++) {
                matrix[i][j] = graph[i][j];
                if (graph[i][j] != INF && i != j)
                    next[i][j] = j;
                else
                    next[i][j] = -1;
            }

        for (k = 0; k < nV; k++) {
            for (i = 0; i < nV; i++) {
                for (j = 0; j < nV; j++) {
                    if (matrix[i][k] + matrix[k][j] < matrix[i][j]) {
                        matrix[i][j] = matrix[i][k] + matrix[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }
        printMatrix(matrix);
        printAllPaths(next);
    }

    void printMatrix(int matrix[][]) {
        for (int i = 0; i < nV; ++i) {
            for (int j = 0; j < nV; ++j) {
                if (matrix[i][j] == INF)
                    System.out.print("INF ");
                else
                    System.out.print(matrix[i][j] + "  ");
            }
            System.out.println();
        }
    }

    void printPath(int u, int v, int next[][]) {
        if (next[u][v] == -1) {
            System.out.print("Khong co duong di");
            return;
        }
        System.out.print(u);
        while (u != v) {
            u = next[u][v];
            System.out.print(" -> " + u);
        }
    }

    void printAllPaths(int next[][]) {
        System.out.println("\nDuong di ngan nhat:");
        for (int i = 0; i < nV; i++) {
            for (int j = 0; j < nV; j++) {
                if (i != j) {
                    System.out.print(i + " den " + j + ": ");
                    printPath(i, j, next);
                    System.out.println();
                }
            }
        }
    }

    public static void main(String[] args) {
        int graph[][] = { { 0, 3, INF, 5 }, { 2, 0, INF, 4 }, { INF, 1, 0, INF }, { INF, INF, 2, 0 } };
        FloydWarshall a = new FloydWarshall();
        a.floydWarshall(graph);
    }
}