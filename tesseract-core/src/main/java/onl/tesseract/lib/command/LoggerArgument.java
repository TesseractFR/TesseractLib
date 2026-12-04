package onl.tesseract.lib.command;

import onl.tesseract.commandBuilder.CommandArgument;
import onl.tesseract.commandBuilder.CommandArgumentBuilderSteps;
import onl.tesseract.lib.logger.LoggerFactory;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LoggerArgument extends CommandArgument<String> {

    public LoggerArgument(@NotNull String name) {
        super(name);
    }

    @Override
    public void define(CommandArgumentBuilderSteps.@NotNull Parser<String> builder) {
        builder.parser((input, env) -> input)
               .tabCompleter((input, env) -> List.copyOf(LoggerFactory.getKnownLoggers()));
    }
}
