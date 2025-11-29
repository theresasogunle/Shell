import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.*;

public class Main {
    static void main(String[] args) {
        CommandHandler commandHandler = new CommandHandler();
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("$ ");
                String input = scanner.nextLine();
                commandHandler.handleCommand(input);
            }
        }
    }
}

interface Command {
    void execute(String arguments, Optional<String> commandName);
}

class CommandHandler {
    private final Map<String, Command> commands = new HashMap<>();

    public CommandHandler() {
        commands.put("echo", new EchoCommand());
        commands.put("exit", new ExitCommand());
        commands.put("type", new TypeCommand());
        commands.put("pwd", new PwdCommand());
    }

    public void handleCommand(String input) {
        String[] parts = input.split(" ", 2);
        String commandName = parts[0];
        String arguments = parts.length > 1 ? parts[1] : "";

        Command command = commands.get(commandName);
        if (command != null) {
            command.execute(arguments, Optional.empty());
        } else {
            Command extCommand = new ExternalCommand();
            extCommand.execute(arguments, Optional.of(commandName));
        }
    }
}

class EchoCommand implements Command {
    @Override
    public void execute(String arguments, Optional<String> commandName) {
        System.out.println(arguments);
    }
}

class ExitCommand implements Command {
    @Override
    public void execute(String arguments, Optional<String> commandName) {
        System.exit(0);
    }
}

class TypeCommand implements Command {
    private static final Set<String> BUILTIN_COMMANDS = new HashSet<>();

    static {
        BUILTIN_COMMANDS.add("echo");
        BUILTIN_COMMANDS.add("exit");
        BUILTIN_COMMANDS.add("type");
        BUILTIN_COMMANDS.add("pwd");
    }

    // need to add path search logic for valid or invalid commands and handle the edge cases
    // gracefully.
    String path = System.getenv("PATH");
    String[] dirs = path == null ? new String[0] : path.split(File.pathSeparator);

    @Override
    public void execute(String arguments, Optional<String> commandName) {
        if (BUILTIN_COMMANDS.contains(arguments)) {
            System.out.println(arguments + " is a shell builtin");
        } else if (dirs.length > 0) {
            // Logic to check if the command exists in any of the directories in PATH
            boolean found = false;
            // System.out.println("path dirs length: " + dirs.length);
            // System.out.println("path name: " + path);
            for (String dir : dirs) {
                // print debug for dir
                // System.out.println("Checking directory: " + dir);
                File file = new File(dir, arguments);
                if (file.exists() && file.canExecute()) {
                    System.out.println(arguments + " is " + file);
                    found = true;
                    break;
                }
            }
            if (!found) {
                System.out.println(arguments + ": not found");
            }
        } else {
            System.out.println(arguments + ": not found");
        }
    }


}

class ExternalCommand implements Command {
    @Override
    public void execute(String arguments, Optional<String> commandName) {
        String path = System.getenv("PATH");
        String[] dirs = path == null ? new String[0] : path.split(File.pathSeparator);
        if (dirs.length > 0) {
            boolean found = false;
            for (String dir : dirs) {
                File file = new File(dir, commandName.get());
                if (file.exists() && file.canExecute()) {
                    found = true;
                    List<String> commandParts = new ArrayList<>();

                    // Add the command name first
                    String cmd = commandName.get();
                    commandParts.add(cmd);


                    String[] argumentStrings = arguments.trim().split("\\s+");

                    // Add all the parsed arguments to the list
                    // We use addAll to append the array contents
                    commandParts.addAll(Arrays.asList(argumentStrings));


                    try {
                        ProcessBuilder builder = new ProcessBuilder(commandParts);
                        builder.redirectErrorStream(true);
                        Process process = builder.start();

                        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                        String line;
                        while ((line = reader.readLine()) != null) {
                            System.out.println(line);
                        }


                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }


                }
            }
            if (!found) {
                System.out.println(commandName.get() + ": command not found");
            }
        }

    }
}

class PwdCommand implements Command {
    @Override
    public void execute(String arguments, Optional<String> commandName) {
        String path = System.getProperty("user.dir");
        System.out.println(path);
    }
}