
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            String inp = sc.nextLine();
            // if (inp == "exit") {
            //     break;
            // }
            if (inp.equals("exit")) {
                break;
            } else if (inp.startsWith("echo ")) {
                System.out.println(inp.substring(5));
            } else if (inp.startsWith("type ")) {
                String cmd = inp.substring(5);
                if (cmd.equals("echo ") || cmd.equals("type") || cmd.equals("exit ")) {
                    System.out.println(cmd + " is a shell builtin");
                } else {
                    System.out.println(cmd + ": not found");
                }
            } else {
                System.out.println(inp + ": command not found");
            }

        }
    }
}
