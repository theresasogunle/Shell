import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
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

                     if(type.equals("exit") || type.equals("echo") || type.equals("type")) {
                         System.out.println(type+" is a shell builtin");
                     }else {
                         System.out.println(type+": not found");
                     }
                     break;
                 default:
                     System.out.println(command + ": command not found");
             }
         }
    }
}
