package analyzer.app;

import analyzer.app.cli.CommandLineOptions;
import analyzer.app.cli.CommandLineParser;
import analyzer.app.facade.ApplicationFacade;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        try {
            CommandLineOptions options = CommandLineParser.parse(args);
            if (options.help()) {
                System.out.print(CommandLineParser.help());
                return;
            }
            new ApplicationFacade(options).run(System.in, System.out);
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.err.print(CommandLineParser.help());
            System.exit(2);
        }
    }
}
