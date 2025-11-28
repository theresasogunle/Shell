import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    static void main(String[] args) throws Exception {
        // call parsePath

        while (true) {
            System.out.print("$ ");
            Scanner sc = new Scanner(System.in);
            String command = sc.nextLine();
            String[] cmdArgs = command.split(" ");
            String cmd = cmdArgs[0];

            switch (cmd) {
                case "exit":
                    System.exit(0);
                    break;
                case "echo":
                    List<String> list = new ArrayList<String>(Arrays.asList(cmdArgs));
                    list.removeFirst();
                    String joined = String.join(" ", list);
                    System.out.println(joined);
                    break;
                case "type":
                    String type = cmdArgs[1];

                    if (type.equals("exit") || type.equals("echo") || type.equals("type")) {
                        System.out.println(type + " is a shell builtin");
                    } else {
                        parsePath(command, type);
                    }
                    break;
                default:
                    System.out.println(command + ": command not found");
            }
        }
    }

    public static void parsePath(String command, String cmdName) {
        String envPath = System.getenv("PATH");
        String separator = File.pathSeparator;
        String[] pathsArray = envPath.split(separator);
        // convert to arrayList
        ArrayList<String> paths = new ArrayList<>(Arrays.asList(pathsArray));
        boolean hasCmdName = false;

        for (String path : paths) {

            boolean isPresentExact = path.contains(cmdName);
            if (isPresentExact) {
                boolean isExecutable = Files.isExecutable(Path.of(path));
                boolean exists = Files.exists(Path.of(path));

                if (exists && !isExecutable) {
                    continue;
                }

                if (isExecutable) {
                    System.out.println(command + " is " + path);
                    hasCmdName = true;

                }

            }
        }

        if (!hasCmdName) {
            System.out.println(command + ": not found");
        }
    }
}
