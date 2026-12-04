package onl.tesseract.lib.command;

import onl.tesseract.commandBuilder.CommandArgument;
import onl.tesseract.commandBuilder.CommandArgumentBuilderSteps;
import org.jetbrains.annotations.NotNull;
import org.slf4j.event.Level;

import java.util.Arrays;

public class LevelArgument extends CommandArgument<Level> {

    public LevelArgument(@NotNull String name) {
        super(name);
    }

    @Override
    public void define(CommandArgumentBuilderSteps.@NotNull Parser<Level> builder) {
        builder.parser((input, env) -> Level.valueOf(input))
               .tabCompleter((input, env) -> Arrays.stream(Level.values()).map(Level::name).toList())
               .errorHandler(IllegalArgumentException.class, "Invalid level");
    }
}
