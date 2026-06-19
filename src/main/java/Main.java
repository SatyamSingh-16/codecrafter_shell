
import java.io.File;
import java.io.PrintWriter;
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

                int redirectIndex = findRedirectIndex(parts);
                String redirectType = null;

                if (redirectIndex != -1) {
                    redirectType = parts.get(redirectIndex);
                }

                StringBuilder output = new StringBuilder();

                int end = (redirectIndex == -1) ? parts.size() : redirectIndex;

                for (int i = 1; i < end; i++) {

                    if (i > 1) {
                        output.append(" ");
                    }

                    output.append(parts.get(i));
                }

                if ("2>".equals(redirectType)) {

                    String fileName = parts.get(redirectIndex + 1);

                    // create empty stderr file
                    try (PrintWriter pw = new PrintWriter(fileName)) {
                        // intentionally empty
                    }

                    System.out.println(output);

                } else if (redirectIndex != -1 && !"2>".equals(redirectType)) {

                    String fileName = parts.get(redirectIndex + 1);

                    boolean append
                            = ">>".equals(redirectType)
                            || "1>>".equals(redirectType);

                    try (PrintWriter pw
                            = new PrintWriter(
                                    new java.io.FileWriter(fileName, append)
                            )) {

                        pw.println(output);
                    }

                } else {

                    System.out.println(output);
                }
            } else if (inp.startsWith("type ")) {

                List<String> parts = parseArguments(inp);
                String cmd = parts.get(1);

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

                int redirectIndex = findRedirectIndex(parts);

                String outputFile = null;
                String errorFile = null;
                boolean appendOutput = false;

                if (redirectIndex != -1) {

                    String redirectType = parts.get(redirectIndex);

                    if (redirectType.equals("2>")) {

                        errorFile = parts.get(redirectIndex + 1);

                    } else {

                        outputFile = parts.get(redirectIndex + 1);

                        if (redirectType.equals(">>")
                                || redirectType.equals("1>>")) {

                            appendOutput = true;
                        }
                    }

                    parts = new ArrayList<>(
                            parts.subList(0, redirectIndex)
                    );
                }

                String command = parts.get(0);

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

                List<String> commandList = new ArrayList<>(parts);

                ProcessBuilder pb = new ProcessBuilder(commandList);
                pb.environment().put(
                        "PATH",
                        System.getenv("PATH")
                );

                pb.directory(currentDirectory);

                if (outputFile != null) {

                    if (appendOutput) {

                        pb.redirectOutput(
                                ProcessBuilder.Redirect.appendTo(
                                        new File(outputFile)
                                )
                        );

                    } else {

                        pb.redirectOutput(
                                new File(outputFile)
                        );
                    }

                } else {

                    pb.redirectOutput(
                            ProcessBuilder.Redirect.INHERIT
                    );
                }

                if (errorFile != null) {
                    pb.redirectError(new File(errorFile));
                } else {
                    pb.redirectError(ProcessBuilder.Redirect.INHERIT);
                }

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

    static int findRedirectIndex(List<String> parts) {

        for (int i = 0; i < parts.size(); i++) {

            String token = parts.get(i);

            if (token.equals(">")
                    || token.equals("1>")
                    || token.equals("2>") || token.equals(">>")
                    || token.equals("1>>")) {

                return i;
            }
        }

        return -1;
    }
}
