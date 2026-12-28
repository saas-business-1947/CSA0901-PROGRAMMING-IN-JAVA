package healthcentre.app;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * Usage: java healthcentre.app.HealthCentreApp date branchCode [commandFile]
 * Commands are read from the keyboard when no file is given. An empty line or EOF ends keyboard input.
 */
public class HealthCentreApp {

    public static void main(String[] args) throws FileNotFoundException {
        if (args.length < 2) {
            System.out.println("Usage: HealthCentreApp <yyyy-mm-dd> <branch code> [command file]");
            return;
        }
        CommandRunner runner = new CommandRunner(LocalDate.parse(args[0]), args[1]);
        boolean fromFile = args.length > 2;
        try (Scanner in = fromFile ? new Scanner(new File(args[2])) : new Scanner(System.in)) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty() && !fromFile) {
                    break;
                }
                if (line.isEmpty() || line.startsWith("#")) {
                    System.out.println(line);
                    continue;
                }
                if (fromFile) {
                    System.out.println("> " + line);
                }
                System.out.println("  " + runner.run(line));
            }
        }
    }
}
