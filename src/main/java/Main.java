import java.util.Scanner;

public class Main {

    static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.println("Welcome to your YouTube Summary");
        System.out.println("Please paste your video URL:");

        String VideoUrl = input.nextLine();

        System.out.println("Seu YouTube Video URL: " + VideoUrl);


    }
}