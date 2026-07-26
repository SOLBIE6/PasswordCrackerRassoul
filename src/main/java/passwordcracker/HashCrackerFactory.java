package passwordcracker;


public class HashCrackerFactory {

    public static final String BRUTE = "BRUTE";
    public static final String DICO = "DICO";

    private static final String DEFAULT_DICTIONARY_PATH = "dictionaries/dictionary.txt";

    
    public static HashCracker create(String method) {
        if (method == null) {
            throw new IllegalArgumentException("La méthode ne peut pas être nulle");
        }
        switch (method.toUpperCase()) {
            case BRUTE:
                return new BruteForceHashCracker();
            case DICO:
                return new DictionaryHashCracker(DEFAULT_DICTIONARY_PATH);
            default:
                throw new IllegalArgumentException("Méthode inconnue : " + method
                        + " (attendu : " + BRUTE + " ou " + DICO + ")");
        }
    }
}
