import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Serveur 2 — Port 1100
 * Services : matrices, systèmes linéaires, optimisation
 *
 * Lancement :  java ServeurAdvanced
 */
public class ServeurAdvanced {
    public static final int PORT = 1100;

    public static void main(String[] args) {
        try {
            CalculServiceAdvancedImpl obj = new CalculServiceAdvancedImpl();

            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(PORT);
                System.out.println("[ServeurAdvanced] Registre RMI créé sur le port " + PORT);
            } catch (Exception e) {
                registry = LocateRegistry.getRegistry(PORT);
                System.out.println("[ServeurAdvanced] Registre RMI existant réutilisé (port " + PORT + ")");
            }

            registry.rebind("CalculServiceAdvanced", obj);
            System.out.println("[ServeurAdvanced] ✔  Service 'CalculServiceAdvanced' enregistré.");
            System.out.println("[ServeurAdvanced] ✔  Prêt — en attente de connexions...");
            System.out.println("[ServeurAdvanced]    Services : addMatrix, multiplyMatrix, determinant,");
            System.out.println("[ServeurAdvanced]               solveLinearSystem, solveLinearProgram");
        } catch (Exception e) {
            System.err.println("[ServeurAdvanced] ERREUR : " + e);
            e.printStackTrace();
        }
    }
}
