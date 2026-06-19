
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

                List<String> parts = parseArguments(inp);

                for (int i = 1; i < parts.size(); i++) {

                    if (i > 1) {
                        System.out.print(" ");
                    }

                    System.out.print(parts.get(i));
                }

                System.out.println();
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

                List<String> parts = parseArguments(inp);

                if (parts.isEmpty()) {
                    continue;
                }

                String command = parts.get(0);

                String envPath = System.getenv("PATH");
                String[] dirs = envPath.split(File.pathSeparator);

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

                commandList.add(executable.getAbsolutePath());

                for (int i = 1; i < parts.size(); i++) {
                    commandList.add(parts.get(i));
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

    static List<String> parseArguments(String input) {

        List<String> args = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        for (int i = 0; i < input.length(); i++) {

            char ch = input.charAt(i);

            // Backslash outside quotes
            if (ch == '\\' && !inSingleQuote && !inDoubleQuote) {

                if (i + 1 < input.length()) {
                    current.append(input.charAt(i + 1));
                    i++;
                }
            } // Backslash inside double quotes
            else if (ch == '\\' && inDoubleQuote) {

                if (i + 1 < input.length()) {

                    char next = input.charAt(i + 1);

                    if (next == '"' || next == '\\') {
                        current.append(next);
                        i++;
                    } else {
                        current.append('\\');
                    }
                } else {
                    current.append('\\');
                }
            } else if (ch == '\'' && !inDoubleQuote) {
                inSingleQuote = !inSingleQuote;
            } else if (ch == '"' && !inSingleQuote) {
                inDoubleQuote = !inDoubleQuote;
            } else if (Character.isWhitespace(ch)
                    && !inSingleQuote
                    && !inDoubleQuote) {

                if (current.length() > 0) {
                    args.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(ch);
            }
        }

        if (current.length() > 0) {
            args.add(current.toString());
        }

        return args;
    }
}
