import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Serveur 2 — Port 1100
 * Matrices · LU · LP/ILP · Analyse de fonctions
 */
public interface CalculServiceAdvanced extends Remote {

    // ── Matrices ──────────────────────────────────────────────────────────
    double[][] addMatrix     (double[][] a, double[][] b)                       throws RemoteException;
    double[][] multiplyMatrix(double[][] a, double[][] b)                       throws RemoteException;
    double     determinant   (double[][] matrix)                                throws RemoteException;

    // ── Système Ax = b ─────────────────────────────────────────────────────
    double[]   solveLinearSystem (double[][] A, double[] b)                     throws RemoteException;

    // ── Optimisation LP / ILP ──────────────────────────────────────────────
    double[]   solveLinearProgram(double[] objective, double[][] A, double[] b,
                                  String[] operators, boolean maximize,
                                  boolean integerSolution)                      throws RemoteException;

    // ── Analyse de fonctions ───────────────────────────────────────────────

    /** Évalue f(x) sur [xMin,xMax] en n points équidistants. */
    double[]   evalFunction         (String expr, double xMin, double xMax, int n) throws RemoteException;

    /**
     * Calcule la dérivée numérique (ordre 1 ou 2) de f sur [xMin,xMax] en n points.
     * Un seul appel RMI pour tout le tableau (bien plus efficace que n appels).
     */
    double[]   evalDerivativeArray  (String expr, double xMin, double xMax, int n, int order) throws RemoteException;

    /** Dérivée numérique en un point x (ordre 1 ou 2). */
    double     derivative           (String expr, double x, int order)          throws RemoteException;

    /** Zéros de f sur [xMin,xMax] — balayage + bisection. */
    double[]   findZeros            (String expr, double xMin, double xMax)     throws RemoteException;

    /**
     * Extrema locaux.  Retourne tableau Nx3 :  [x, f(x), type]
     *   type = +1 → maximum local,  −1 → minimum local
     */
    double[][] findExtrema          (String expr, double xMin, double xMax)     throws RemoteException;

    /** Intégrale de Simpson composite sur [a,b]. */
    double     integrate            (String expr, double a, double b, int panels) throws RemoteException;

    /**
     * Asymptotes verticales de f sur [xMin,xMax].
     * Retourne les abscisses détectées.
     */
    double[]   findVerticalAsymptotes  (String expr, double xMin, double xMax)  throws RemoteException;

    /**
     * Asymptotes horizontales (limites à ±∞).
     * Retourne un tableau des valeurs y asymptotiques.
     */
    double[]   findHorizontalAsymptotes(String expr, double xMin, double xMax)  throws RemoteException;
}
