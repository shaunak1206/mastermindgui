/* ECE422C Mastermind Multiplayer Lab
 * SecretCodeGenerator 
 * 
 * This class generates random secret codes using the Singleton pattern.
 * NO MODIFICATIONS NEEDED - This is provided as-is.
 */

import java.util.Random;

/**
 * Generates random secret codes for Mastermind games.
 * 
 * <p>This class implements the Singleton pattern to ensure only one instance
 * exists. It generates random secret codes using the colors defined in
 * GameConfiguration.
 * 
 * <p>Each generated code has a length equal to GameConfiguration.pegNumber
 * and uses colors from GameConfiguration.colors.
 * 
 * @author Shaunak Kapur
 * @version 1.0
 */
public class SecretCodeGenerator {
    // Singleton instance
    private static SecretCodeGenerator instance = new SecretCodeGenerator();
    
    public static SecretCodeGenerator getInstance() { 
        return instance; 
    }
    
    private Random randomGenerator;
    
    // Private constructor - prevents external instantiation
    private SecretCodeGenerator() {
        randomGenerator = new Random();
    }
    
    /**
     * Generates a new random secret code
     * @return A string of length pegNumber with random colors
     */
    public String getNewSecretCode() {
        String result = "";
        int index, numberOfPegs = GameConfiguration.pegNumber;
        String[] colors = GameConfiguration.colors;
        
        for (int i = 0; i < numberOfPegs; i++) {
            index = randomGenerator.nextInt(colors.length);
            result += colors[index];
        }
        return result;
    }
}
