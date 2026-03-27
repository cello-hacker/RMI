import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Serveur 1 — Port 1099
 * Arithmétique entière + double, fonctions scientifiques, PGCD/PPCM
 */
public interface CalculServiceBasic extends Remote {

    // ── Arithmétique entière ──────────────────────────────────────────────
    int    add     (int a, int b)            throws RemoteException;
    int    subtract(int a, int b)            throws RemoteException;
    int    multiply(int a, int b)            throws RemoteException;
    int    divide  (int a, int b)            throws RemoteException;
    int    pgcd    (int a, int b)            throws RemoteException;
    int    ppcm    (int a, int b)            throws RemoteException;
    int    modulo  (int a, int b)            throws RemoteException;

    // ── Arithmétique double (calculatrice scientifique) ───────────────────
    double addD     (double a, double b)     throws RemoteException;
    double subtractD(double a, double b)     throws RemoteException;
    double multiplyD(double a, double b)     throws RemoteException;
    double divideD  (double a, double b)     throws RemoteException;

    // ── Fonctions mathématiques ───────────────────────────────────────────
    double power(double base, double exp)    throws RemoteException;
    double sqrt (double a)                   throws RemoteException;
    double log  (double a)                   throws RemoteException;
    double ln   (double a)                   throws RemoteException;
    double sin  (double a)                   throws RemoteException;
    double cos  (double a)                   throws RemoteException;
    double tan  (double a)                   throws RemoteException;
    double sinh (double a)                   throws RemoteException;
    double cosh (double a)                   throws RemoteException;
    double tanh (double a)                   throws RemoteException;
}
