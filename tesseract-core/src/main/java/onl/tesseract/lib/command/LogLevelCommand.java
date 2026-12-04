package onl.tesseract.lib.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Argument;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.Perm;
import onl.tesseract.lib.logger.LoggerFactory;
import org.bukkit.command.CommandSender;

@Command(name = "log", permission = @Perm("admin.log"))
public class LogLevelCommand extends CommandContext {

    @Command(name = "level")
    public void levelCommand(@Argument("logger") LoggerArgument loggerArg,
                             @Argument("level") LevelArgument levelArg,
                             CommandSender sender) {
        LoggerFactory.setLogLevel(loggerArg.get(), levelArg.get());
        sender.sendMessage(Component.text(
                "Log level set to " + levelArg.get() + " for logger " + loggerArg.get(), NamedTextColor.RED));
    }
}
