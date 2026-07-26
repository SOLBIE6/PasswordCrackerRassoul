package passwordcracker;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class DictionaryHashCracker implements HashCracker {

    private final String dictionaryPath;
    private long attempts = 0;

    public DictionaryHashCracker(String dictionaryPath) {
        this.dictionaryPath = dictionaryPath;
    }

    @Override
    public String crack(String hash) {
        attempts = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(dictionaryPath))) {
            String word;
            while ((word = reader.readLine()) != null) {
                word = word.trim();
                if (word.isEmpty()) {
                    continue;
                }
                attempts++;
                if (MD5Utils.md5(word).equalsIgnoreCase(hash)) {
                    return word;
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur de lecture du dictionnaire : " + e.getMessage());
        }
        return null;
    }

    
    public long getAttempts() {
        return attempts;
    }
}
