import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class CalculServiceBasicImpl extends UnicastRemoteObject implements CalculServiceBasic {

    public CalculServiceBasicImpl() throws RemoteException { super(); }

    // ── Entier ────────────────────────────────────────────────────────────
    public int add     (int a, int b) throws RemoteException { return a + b; }
    public int subtract(int a, int b) throws RemoteException { return a - b; }
    public int multiply(int a, int b) throws RemoteException { return a * b; }
    public int divide  (int a, int b) throws RemoteException {
        if (b == 0) throw new RemoteException("Division par zéro");
        return a / b;
    }
    public int pgcd(int a, int b) throws RemoteException {
        a = Math.abs(a); b = Math.abs(b);
        while (b != 0) { int t = b; b = a % b; a = t; }
        return a;
    }
    public int ppcm  (int a, int b) throws RemoteException { return Math.abs(a * b) / pgcd(a, b); }
    public int modulo(int a, int b) throws RemoteException { return a % b; }

    // ── Double (opérations de la calculatrice scientifique) ───────────────
    public double addD     (double a, double b) throws RemoteException { return a + b; }
    public double subtractD(double a, double b) throws RemoteException { return a - b; }
    public double multiplyD(double a, double b) throws RemoteException { return a * b; }
    public double divideD  (double a, double b) throws RemoteException {
        if (Math.abs(b) < 1e-300) throw new RemoteException("Division par zéro");
        return a / b;
    }

    // ── Fonctions ─────────────────────────────────────────────────────────
    public double power(double base, double exp) throws RemoteException { return Math.pow(base, exp); }
    public double sqrt (double a) throws RemoteException {
        if (a < 0) throw new RemoteException("Racine carrée d'un nombre négatif");
        return Math.sqrt(a);
    }
    public double log(double a) throws RemoteException {
        if (a <= 0) throw new RemoteException("log indéfini pour a ≤ 0");
        return Math.log10(a);
    }
    public double ln(double a) throws RemoteException {
        if (a <= 0) throw new RemoteException("ln indéfini pour a ≤ 0");
        return Math.log(a);
    }
    // ── Trigonométrie en RADIANS ──────────────────────────────────────────
    // sin(π)  → 0  |  cos(π) → -1  |  cos(0) → 1  |  tan(π/4) → 1
    public double sin (double a) throws RemoteException { return trig(Math.sin(a));  }
    public double cos (double a) throws RemoteException { return trig(Math.cos(a));  }
    public double tan (double a) throws RemoteException {
        // tan est indéfini en π/2 + kπ  (cos = 0)
        double c = Math.cos(a);
        if (Math.abs(c) < 1e-14) throw new RemoteException("tan indéfini pour a = π/2 + kπ");
        return trig(Math.sin(a) / c);
    }
    public double sinh(double a) throws RemoteException { return Math.sinh(a); }
    public double cosh(double a) throws RemoteException { return Math.cosh(a); }
    public double tanh(double a) throws RemoteException { return Math.tanh(a); }

    /**
     * Arrondi rigoureux post-calcul trigonométrique.
     * Si le résultat est à moins de 1e-10 d'un entier → retourne l'entier exact.
     * Exemples : cos(π) = -1.0  |  sin(π) = 0.0  |  sin(π/2) = 1.0
     */
    private static double trig(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return v;
        long rounded = Math.round(v);
        return Math.abs(v - rounded) < 1e-10 ? (double) rounded : v;
    }
}
