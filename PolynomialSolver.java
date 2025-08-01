import javax.json.*;
import java.io.FileInputStream;
import java.util.*;

public class PolynomialSolver {

    public static void main(String[] args) throws Exception {
        String filePath = "input.json";

        JsonReader reader = Json.createReader(new FileInputStream(filePath));
        JsonObject json = reader.readObject();
        reader.close();

        JsonObject keys = json.getJsonObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        List<double[]> matrix = new ArrayList<>();
        int count = 0;

        for (String key : json.keySet()) {
            if (key.equals("keys")) continue;

            int x = Integer.parseInt(key);
            JsonObject root = json.getJsonObject(key);
            int base = Integer.parseInt(root.getString("base"));
            String valueStr = root.getString("value");

            long y = Long.parseLong(valueStr, base);

            double[] row = new double[k + 1];
            for (int i = 0; i < k; i++) {
                row[i] = Math.pow(x, k - i - 1);
            }
            row[k] = y;

            matrix.add(row);
            count++;
            if (count == k) break;
        }

        double[][] augmentedMatrix = new double[k][k + 1];
        for (int i = 0; i < k; i++) {
            augmentedMatrix[i] = matrix.get(i);
        }

        double[] coefficients = gaussianElimination(augmentedMatrix);

        System.out.println("Polynomial Coefficients:");
        for (int i = 0; i < coefficients.length; i++) {
            System.out.printf("a%d = %.0f\n", i, coefficients[i]);
        }
    }

    private static double[] gaussianElimination(double[][] mat) {
        int n = mat.length;

        for (int i = 0; i < n; i++) {
            // Pivot
            int maxRow = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(mat[k][i]) > Math.abs(mat[maxRow][i])) {
                    maxRow = k;
                }
            }

            double[] temp = mat[i];
            mat[i] = mat[maxRow];
            mat[maxRow] = temp;

            for (int k = i + 1; k < n; k++) {
                double factor = mat[k][i] / mat[i][i];
                for (int j = i; j <= n; j++) {
                    mat[k][j] -= factor * mat[i][j];
                }
            }
        }

        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            x[i] = mat[i][n] / mat[i][i];
            for (int k = i - 1; k >= 0; k--) {
                mat[k][n] -= mat[k][i] * x[i];
            }
        }

        return x;
    }
}