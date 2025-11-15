package server;

import org.omg.CORBA.ORB;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.CosNaming.NameComponent;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;
import corbaBanque.*;
import service.BanqueImpl;

public class BanqueServer {
    public static void main(String[] args) {
        try {
            System.out.println("=== DÉMARRAGE DU SERVEUR CORBA BANQUE ===");

            // Initialiser l'ORB
            ORB orb = ORB.init(args, null);

            // Initialiser le POA
            POA rootPOA = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootPOA.the_POAManager().activate();

            // Créer le servant
            BanqueImpl servantBanque = new BanqueImpl();

            // Obtenir la référence CORBA
            org.omg.CORBA.Object ref = rootPOA.servant_to_reference(servantBanque);
            IBanqueRemote href = IBanqueRemoteHelper.narrow(ref);

            // Obtenir le service de nommage
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);

            // Enregistrer le service
            String nomService = "BanqueService";
            NameComponent[] chemin = ncRef.to_name(nomService);
            ncRef.rebind(chemin, href);

            System.out.println(" Serveur CORBA démarré avec succès");
            System.out.println(" Service enregistré sous le nom: " + nomService);
            System.out.println(" En attente de requêtes clients...");

            // Mettre l'ORB en écoute
            orb.run();

        } catch (Exception e) {
            System.err.println(" Erreur lors du démarrage du serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}