package passwordcracker;


public class Main {

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        System.setErr(new java.io.PrintStream(System.err, true, java.nio.charset.StandardCharsets.UTF_8));

        String method = null;
        String hash = null;

        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("-m")) {
                method = args[i + 1];
            } else if (args[i].equals("-h")) {
                hash = args[i + 1];
            }
        }

        if (method == null || hash == null) {
            System.out.println("Usage : passwordCracker -m <BRUTE|DICO> -h <hashMD5>");
            System.exit(1);
        }

        try {
            HashCracker cracker = HashCrackerFactory.create(method);

            long startTime = System.currentTimeMillis();
            String result = cracker.crack(hash);
            long endTime = System.currentTimeMillis();

            System.out.println("Méthode utilisée : " + method.toUpperCase());
            if (result != null) {
                System.out.println("Password found: " + result);
            } else {
                System.out.println("Password not found");
            }
            System.out.println("Temps d'exécution : " + (endTime - startTime) + " ms");

            if (cracker instanceof DictionaryHashCracker) {
                System.out.println("Nombre de tentatives : " + ((DictionaryHashCracker) cracker).getAttempts());
            } else if (cracker instanceof BruteForceHashCracker) {
                System.out.println("Nombre de tentatives : " + ((BruteForceHashCracker) cracker).getAttempts());
            }

        } catch (IllegalArgumentException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(1);
        }
    }
}
