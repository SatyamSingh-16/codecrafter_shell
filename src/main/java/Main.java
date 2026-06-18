
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.print("$ ");
            String inp = sc.nextLine();

            if (inp.equals("exit")) {
                break;
            } else if (inp.equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
            } else if (inp.startsWith("echo ")) {
                System.out.println(inp.substring(5));
            } else if (inp.startsWith("type ")) {

                String cmd = inp.substring(5);

                if (cmd.equals("echo")
                        || cmd.equals("exit")
                        || cmd.equals("type")
                        || cmd.equals("pwd")) {

                    System.out.println(cmd + " is a shell builtin");
                } else {

                    String path = System.getenv("PATH");
                    String[] dirs = path.split(File.pathSeparator);

                    boolean found = false;

                    for (String dir : dirs) {

                        File file = new File(dir, cmd);

                        if (file.exists() && file.canExecute()) {
                            System.out.println(cmd + " is " + file.getAbsolutePath());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println(cmd + ": not found");
                    }
                }
            } else {

                String[] parts = inp.split(" ");
                String command = parts[0];

                String path = System.getenv("PATH");
                String[] dirs = path.split(File.pathSeparator);

                File executable = null;

                for (String dir : dirs) {

                    File file = new File(dir, command);

                    if (file.exists() && file.canExecute()) {
                        executable = file;
                        break;
                    }
                }

                if (executable == null) {
                    System.out.println(command + ": command not found");
                    continue;
                }

                List<String> commandList = new ArrayList<>();
                commandList.add(command);

                for (int i = 1; i < parts.length; i++) {
                    commandList.add(parts[i]);
                }

                ProcessBuilder pb = new ProcessBuilder(commandList);
                pb.inheritIO();

                Process process = pb.start();
                process.waitFor();
            }
        }

        sc.close();
    }
}
