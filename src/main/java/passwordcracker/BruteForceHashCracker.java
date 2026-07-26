package passwordcracker;

public class BruteForceHashCracker implements HashCracker {

    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz";
    private static final int MAX_LENGTH = 4;

    private long attempts = 0;
    private String found = null;

    @Override
    public String crack(String hash) {
        attempts = 0;
        found = null;
        for (int length = 1; length <= MAX_LENGTH && found == null; length++) {
            char[] candidate = new char[length];
            tryCombinations(candidate, 0, hash);
        }
        return found;
    }

    
    private void tryCombinations(char[] candidate, int position, String hash) {
        if (found != null) {
            return;
        }
        if (position == candidate.length) {
            String word = new String(candidate);
            attempts++;
            if (MD5Utils.md5(word).equalsIgnoreCase(hash)) {
                found = word;
            }
            return;
        }
        for (int i = 0; i < ALPHABET.length(); i++) {
            candidate[position] = ALPHABET.charAt(i);
            tryCombinations(candidate, position + 1, hash);
            if (found != null) {
                return;
            }
        }
    }

   
    public long getAttempts() {
        return attempts;
    }
}
