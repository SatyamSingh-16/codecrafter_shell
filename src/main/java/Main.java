
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        File currentDirectory = new File(System.getProperty("user.dir"));

        while (true) {

            System.out.print("$ ");
            String inp = sc.nextLine();

            if (inp.equals("exit")) {
                break;
            } else if (inp.equals("pwd")) {
                System.out.println(currentDirectory.getAbsolutePath());
            } else if (inp.startsWith("cd ")) {

                String path = inp.substring(3);

                File target;

                if (path.equals("~")) {

                    String home = System.getenv("HOME");
                    target = new File(home);

                } else if (path.startsWith("/")) {

                    target = new File(path);

                } else {
                    target = new File(currentDirectory, path);
                }

                target = target.getCanonicalFile();

                if (target.exists() && target.isDirectory()) {
                    currentDirectory = target;
                } else {
                    System.out.println("cd: " + path + ": No such file or directory");
                }
            } else if (inp.startsWith("echo ")) {
                System.out.println(inp.substring(5));
            } else if (inp.startsWith("type ")) {

                String cmd = inp.substring(5);

                if (cmd.equals("echo")
                        || cmd.equals("exit")
                        || cmd.equals("type")
                        || cmd.equals("pwd")
                        || cmd.equals("cd")) {

                    System.out.println(cmd + " is a shell builtin");
                } else {

                    String envPath = System.getenv("PATH");
                    String[] dirs = envPath.split(File.pathSeparator);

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

                String envPath = System.getenv("PATH");
                String[] dirs = envPath.split(File.pathSeparator);

                boolean found = false;

                for (String dir : dirs) {

                    File file = new File(dir, command);

                    if (file.exists() && file.canExecute()) {
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    System.out.println(command + ": command not found");
                    continue;
                }

                List<String> commandList = new ArrayList<>();

                for (String part : parts) {
                    commandList.add(part);
                }

                ProcessBuilder pb = new ProcessBuilder(commandList);

                pb.directory(currentDirectory);
                pb.inheritIO();

                Process process = pb.start();
                process.waitFor();
            }
        }

        sc.close();
    }
}
