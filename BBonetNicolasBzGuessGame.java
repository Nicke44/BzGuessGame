import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class BBonetNicolasBzGuessGame {

    // Class Random and Scanner from external libraries
    private static final Scanner scanner = new Scanner(System.in);
    private static final Random random = new Random();

    // Game constants
    private static final int MAX_ATTEMPTS = 20;
    private static final int MAX_LETTERS = 4;
    private static final char[] CHARSET = {'a', 'b', 'c', 'd', 'e', 'f'};
    private static final int COST_LETTER = 5;

    // Game variables
    private static String secretCode;
    private static String userGuess;
    private static int remainingAttempts;
    private static final char[] boughtLetters = new char[MAX_LETTERS];
    private static int numberBoughtLetters;

    // Game history in arraylist of strings
    private static final ArrayList<String> history = new ArrayList<String>();

    // Enum for commands (for better implementation of new commands)
    private enum Commands {

        // Enum commands with description as contructor
        NEW("Start over a new game."),
        HELP("Display a help screen explaining the game rules and game commands."),
        BUY("Buy one letter of the secret code at its right position (decreases attempts by 5!)."),
        H("Show history of all guesses and evaluations."),
        R("Reveal the ‘secret code’ and continue (for debug purposes only)."),
        P("Preset the ‘secret code’ with the next input (for debug purposes only)."),
        Q("Reveal the solution and quit the game.");

        private final String description;       // Variable for description of command
        Commands(String description) {
            this.description = description;
        }       // Constructor for adding a description to each command

        // Method for performing the action of each command
        public void performAction() {
            switch (this) {
                case NEW:
                    performNewGame();
                    break;
                case HELP:
                    performHelp();
                    break;
                case BUY:
                    performBuy();
                    break;
                case H:
                    performShowHistory();
                    break;
                case R:
                    performRevealSecretCode();
                    break;
                case P:
                    performPresetSecretCode();
                    break;
                case Q:
                    performQuitGame();
                    break;
                default:
                    break;
            }
        }

        // Implementation of methods for performing the action of each command
        private void performNewGame() {
            initGame();
            startRound();
            System.exit(0);
        }

        private static void performHelp() {
            System.out.println("\n*************************************************");
            System.out.println("*            BzGuessGame Instructions           *");
            System.out.println("*************************************************");
            System.out.println("* Welcome to BzGuessGame! The objective is to   *");
            System.out.println("* guess the secret code within " + MAX_ATTEMPTS + " attempts.     *");
            System.out.println("* The secret code is a combination of " + MAX_LETTERS + " letters *");
            System.out.print("* chosen from the charset: [ ");
            for (char charset : CHARSET) {
                System.out.print(charset + " ");
            }
            System.out.println("].     *");
            System.out.println("*************************************************\n");

        }

        private void performBuy() {
            if (remainingAttempts <= COST_LETTER) {
                System.out.println("\tNot enough attempts to buy a letter!");
            }else if(numberBoughtLetters == MAX_LETTERS){
                System.out.println("\tYou already bought all the letters!");
            }else {
                System.out.println("\tYou bought a letter!");
                do {
                    int index = random.nextInt(MAX_LETTERS);
                    if (boughtLetters[index] == '.') {
                        boughtLetters[index] = secretCode.charAt(index);
                        System.out.print("\t\tLetters bought: ");
                        for (char c : boughtLetters) {
                            System.out.print(c + " ");
                        }
                        System.out.println();
                        break;
                    }
                } while (true);
                remainingAttempts -= COST_LETTER;
                numberBoughtLetters++;
            }
        }

        private void performShowHistory() {
            System.out.println("\tHistory:");
            if (history.isEmpty()) {
                System.out.println("\t\tNo history yet!");
                return;
            }
            for (String s : history) {
                System.out.println("\t\t" + s);
            }
        }

        private void performRevealSecretCode() {
            System.out.println("\tThe secret code is: " + secretCode);
        }

        private void performPresetSecretCode() {
            String inputCode = null;
            while (inputCode == null) {
                System.out.print("\tEnter the new secret code: ");
                inputCode = validateInputCode(scanner.nextLine().toLowerCase().trim());
            }
            secretCode = inputCode;
        }

        private void performQuitGame() {
            System.out.println("*********************************");
            System.out.println("*   The secret code was: " + secretCode + "   *");
            System.out.println("*********************************");
            System.exit(0);
        }

    }


    public static void main(String[] args) {
        writeInitialInfo();
        writeCommands();
        do {
            initGame();
            startRound();
        }while (repeatGame());
        System.out.println("\n* Thanks for playing! *");
        System.exit(0);
    }

    public static boolean repeatGame(){
        System.out.print("\nDo you want to play again? (y/n): ");
        String input = scanner.nextLine().toLowerCase().trim();
        if(input.equals("y")){
            return true;
        }else if(input.equals("n")){
            return false;
        }else{
            System.out.println("Invalid input! Please enter 'y' or 'n'!");
            return repeatGame();        // Recursive call of the method (repeat the method until the user enters a valid input)
        }
    }

    public static void writeInitialInfo(){
        System.out.println("\n*************************************************");
        System.out.println("* INTRO TO COMPUTER PROGRAMMING 2023/24 (UNIBZ) *");
        System.out.println("*          FINAL PROJECT FOR EVALUATION         *");
        System.out.println("*                  BzGuessGame                  *");
        System.out.println("*************************************************");
        System.out.println();
    }

    // All commands implemented in enum are showed with their description
    public static void writeCommands(){
        System.out.println("Commands:");
        for (Commands c : Commands.values()) {
            System.out.println("\t'" + c.toString().toLowerCase() + "': " + c.description);
        }
    }

    public static void initGame(){
        System.out.println("\n* Game programmed by Bonet Nicolas *");
        remainingAttempts = MAX_ATTEMPTS;
        secretCode = "";
        userGuess = null;
        numberBoughtLetters = 0;
        for (int i = 0; i < MAX_LETTERS; i++) {
            secretCode += CHARSET[random.nextInt(CHARSET.length)];
            boughtLetters[i] = '.';
        }
        history.clear();
    }

    public static void startRound() {

        while (remainingAttempts > 0) {
            System.out.print(remainingAttempts + ">");
            userGuess = readUserInput();

            if (userGuess == null) {
                continue;       // If the user input is invalid or an action is performed, the loop is repeated
            }
            String feedback = getFeedback();
            System.out.println("\t->\t" + feedback);

            history.add(remainingAttempts + ">" + userGuess + "->" + feedback);     // Add the guess and the feedback to the history
            remainingAttempts--;

            if (feedback.equals("X".repeat(MAX_LETTERS))) {
                System.out.println("*****************************");
                System.out.println("* Congratulations! You win! *");
                System.out.println("*****************************");
                return;
            }
        }
        System.out.println("***************************************");
        System.out.println("* You lost! The secret code was: " + secretCode + " *");
        System.out.println("***************************************");
    }

    private static String getFeedback() {
        // Copy the strings into array of chars[] to avoid modifying the original ones
        char[] userGuessCopy = userGuess.toCharArray();
        char[] secretCodeCopy = secretCode.toCharArray();
        String correctness = "";

        for (int i = 0; i < MAX_LETTERS; i++) {
            if (userGuessCopy[i] == secretCodeCopy[i]) {
                correctness += "X";
                userGuessCopy[i] = '@';
                secretCodeCopy[i] = '#';
                // Letter that matches at the right position are removed from the copy of the strings
            }
        }

        // Check for letters that are in the secret code but not at the right position
        // In case one letter appears, it is removed
        for (int i = 0; i < MAX_LETTERS; i++) {
            if (userGuessCopy[i] != '@') {
                for (int j = 0; j < MAX_LETTERS; j++) {
                    if (userGuessCopy[i] == secretCodeCopy[j]) {
                        correctness += "-";
                        secretCodeCopy[j] = '#';
                        break;
                    }
                }
            }
        }

        return correctness;
    }

    // Method for reading the user input and check if it is a command or a guess
    public static String readUserInput() {

        String input = scanner.nextLine().toLowerCase().trim();

        for (Commands c : Commands.values()) {
            if (input.equals(c.toString().toLowerCase())) {
                c.performAction();
                return null;
            }
        }
        return validateInputCode(input);
    }

    // Method for validating the code entered by the user
    public static String validateInputCode(String input) {
        if (input.length() != MAX_LETTERS) {
            System.out.println("\tInvalid input! Please enter " + MAX_LETTERS + " letters!");
            return null;
        }

        for (char c : input.toCharArray()) {
            if (new String(CHARSET).indexOf(c) == -1) {
                System.out.print("\tInvalid input! Please enter only letters from the charset: [ ");
                for (char charset : CHARSET) {
                    System.out.print(charset + " ");
                }
                System.out.println("]!");
                return null;
            }
        }

        return input;
    }

}