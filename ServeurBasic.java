import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Serveur 1 — Port 1099
 * Services : arithmétique + fonctions scientifiques
 *
 * Lancement :  java ServeurBasic
 */
public class ServeurBasic {
    public static final int PORT = 1099;

    public static void main(String[] args) {
        try {
            CalculServiceBasicImpl obj = new CalculServiceBasicImpl();

            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(PORT);
                System.out.println("[ServeurBasic] Registre RMI créé sur le port " + PORT);
            } catch (Exception e) {
                registry = LocateRegistry.getRegistry(PORT);
                System.out.println("[ServeurBasic] Registre RMI existant réutilisé (port " + PORT + ")");
            }

            registry.rebind("CalculServiceBasic", obj);
            System.out.println("[ServeurBasic] ✔  Service 'CalculServiceBasic' enregistré.");
            System.out.println("[ServeurBasic] ✔  Prêt — en attente de connexions...");
            System.out.println("[ServeurBasic]    Services : add, subtract, multiply, divide,");
            System.out.println("[ServeurBasic]               pgcd, ppcm, modulo, power, sqrt,");
            System.out.println("[ServeurBasic]               log, ln, sin, cos, tan, sinh, cosh, tanh");
        } catch (Exception e) {
            System.err.println("[ServeurBasic] ERREUR : " + e);
            e.printStackTrace();
        }
    }
}
