package br.com.finalcraft.finalconsolefilter.common.commands;

import br.com.finalcraft.evernifecore.EverNifeCore;
import br.com.finalcraft.evernifecore.api.common.commandsender.FCommandSender;
import br.com.finalcraft.evernifecore.commands.finalcmd.annotations.Arg;
import br.com.finalcraft.evernifecore.commands.finalcmd.annotations.FinalCMD;
import br.com.finalcraft.evernifecore.dynamiccommand.DynamicCommand;
import br.com.finalcraft.evernifecore.ecplugin.ECPluginManager;
import br.com.finalcraft.evernifecore.fancytext.FancyFormatter;
import br.com.finalcraft.evernifecore.fancytext.FancyText;
import br.com.finalcraft.evernifecore.locale.FCLocale;
import br.com.finalcraft.evernifecore.locale.LocaleMessage;
import br.com.finalcraft.evernifecore.locale.LocaleType;
import br.com.finalcraft.evernifecore.util.FCMessageUtil;
import br.com.finalcraft.finalconsolefilter.common.FinalConsoleFilter;
import br.com.finalcraft.finalconsolefilter.common.PermissionNodes;
import br.com.finalcraft.finalconsolefilter.common.config.CFSettings;

import java.util.regex.Pattern;

//A rule is free text - a console line may well start with "-" or hold a "--" - so no word is a flag
@FinalCMD(
        aliases = {"finalconsolefilter", "consolefilter"},
        flags = false
)
public class CMDCoreCommand {

    @FCLocale(lang = LocaleType.EN_US, text = "§2§l ▶ §aThe rule §6[§e${rule}§6]§a already exists!")
    @FCLocale(lang = LocaleType.PT_BR, text = "§2§l ▶ §aA regra §6[§e${rule}§6]§a já existe!")
    private static LocaleMessage RULE_ALREADY_EXISTS;

    @FCLocale(lang = LocaleType.EN_US, text = "§2§l ▶ §aConsole Filter LineContainsRule §6[§e${rule}§6]§a added!")
    @FCLocale(lang = LocaleType.PT_BR, text = "§2§l ▶ §aConsole Filter LineContainsRule §6[§e${rule}§6]§a adicionado!")
    private static LocaleMessage LINECONTAINS_RULE_ADDED;

    @FinalCMD.SubCMD(
            subcmd = {"add"},
            permission = PermissionNodes.COMMAND_ADD,
            locales = {
                    @FCLocale(lang = LocaleType.EN_US, text = "§2§l ▶ §aAdd a Rule to exclude any message that CONTAINS this text!"),
                    @FCLocale(lang = LocaleType.PT_BR, text = "§2§l ▶ §aAdiciona uma regra para excluir qualquer mensagem que CONTENHA esse texto!")
            }
    )
    public void add(FCommandSender sender, @Arg("<Text...>") String text) {
        if (!CFSettings.addContains(text)) {
            RULE_ALREADY_EXISTS
                    .addPlaceholder("rule", text)
                    .send(sender);
            return;
        }

        LINECONTAINS_RULE_ADDED
                .addPlaceholder("rule", text)
                .send(sender);
    }

    @FCLocale(lang = LocaleType.EN_US, text = "§2§l ▶ §aConsole Filter RegexRule §6[§e${rule}§6]§a added!")
    @FCLocale(lang = LocaleType.PT_BR, text = "§2§l ▶ §aConsole Filter RegexRule §6[§e${rule}§6]§a adicionada!")
    private static LocaleMessage REGEX_RULE_ADDED;

    @FinalCMD.SubCMD(
            subcmd = {"addRegex"},
            permission = PermissionNodes.COMMAND_ADDREGEX,
            locales = {
                    @FCLocale(lang = LocaleType.EN_US, text = "§2§l ▶ §aAdd a Rule to exclude any message that MATCHES this regex!"),
                    @FCLocale(lang = LocaleType.PT_BR, text = "§2§l ▶ §aAdiciona uma regra para excluir qualquer mensagem que de MATCH nesse regex!")
            }
    )
    public void addRegex(FCommandSender sender, @Arg("<Regex...>") String regex) {
        Pattern pattern = Pattern.compile(regex);

        if (!CFSettings.addRegex(pattern)) {
            RULE_ALREADY_EXISTS
                    .addPlaceholder("rule", regex)
                    .send(sender);
            return;
        }

        REGEX_RULE_ADDED
                .addPlaceholder("rule", regex)
                .send(sender);
    }

    @FCLocale(lang = LocaleType.EN_US, text = "§4§l ▶ §cNo Console Filter §6[§e${rule}§6]§c found to be removed!")
    @FCLocale(lang = LocaleType.PT_BR, text = "§2§l ▶ §aNenhum filtro §6[§e${rule}§6]§a encontrado para ser removido!")
    private static LocaleMessage RULE_NOT_FOUND;

    @FCLocale(lang = LocaleType.EN_US, text = "§2§l ▶ §aConsole Filter Rule §6[§e${rule}§6]§a was removed!")
    @FCLocale(lang = LocaleType.PT_BR, text = "§2§l ▶ §aConsole Filter Rule §6[§e${rule}§6]§a foi removida!")
    private static LocaleMessage RULE_REMOVED;

    @FinalCMD.SubCMD(
            subcmd = {"remove"},
            permission = PermissionNodes.COMMAND_REMOVE
    )
    public void remove(FCommandSender sender, @Arg("<Regex|Text...>") String textOrRegex) {
        LocaleMessage answer = CFSettings.removeRule(textOrRegex) ? RULE_REMOVED : RULE_NOT_FOUND;
        answer.addPlaceholder("rule", textOrRegex)
                .send(sender);
    }

    @FinalCMD.SubCMD(
            subcmd = {"list"},
            permission = PermissionNodes.COMMAND_LIST
    )
    public void list(FCommandSender sender) {

        String straightLine = EverNifeCore.getPlatform().getChatAdapter().straightLineOf("§a§m-§r");
        FancyFormatter formatter = FancyFormatter.of(straightLine);

        int contador = 1;
        for (String contains : CFSettings.getContainsList()) {
            formatter.append(
                    FancyText.of("\n§7  ♦  §eContainsRule-" + (contador++) + " §c§d( ✖ ClickToRemove ✖ )")
                            .setHover("\n§cClick here to remove the Contains: \n\n§e" + contains + "\n")
                            .setClickCommand(removeOnClick(contains))
            );
        }
        for (Pattern pattern : CFSettings.getRegexList()) {
            formatter.append(
                    FancyText.of("\n§7  ♦  §eRegexRule-" + (contador++) + " §c§d( ✖ ClickToRemove ✖ )")
                            .setHover("\n§cClick here to remove the Regex: \n\n§e" + pattern.pattern() + "\n")
                            .setClickCommand(removeOnClick(pattern.pattern()))
            );
        }

        formatter.append("\n");
        formatter.send(sender);
    }

    /**
     * The link behind one {@code list} entry. It is a shortcut to {@code remove}, not a way around it:
     * whoever clicks needs the remove permission, and the answer goes to them. Clickable more than once
     * until the core expires the link.
     */
    private static String removeOnClick(String rule) {
        return DynamicCommand.builder()
                .setAction(context -> {
                    FCommandSender clicker = context.getSender();
                    if (!FCMessageUtil.hasThePermission(clicker, PermissionNodes.COMMAND_REMOVE)) {
                        return;
                    }
                    LocaleMessage answer = CFSettings.removeRule(rule) ? RULE_REMOVED : RULE_NOT_FOUND;
                    answer.addPlaceholder("rule", rule)
                            .send(clicker);
                })
                .setCooldown(1200)
                .setRunOnlyOnce(false)
                .createDynamicCommand()
                .scheduleAndReturnCommandString();
    }

    @FinalCMD.SubCMD(
            subcmd = {"reload"},
            permission = PermissionNodes.COMMAND_RELOAD
    )
    public void reload(FCommandSender sender) {
        //Runs the plugin's own reload hook and answers the sender - both, so a reload from here and a
        //reload from the core behave the same.
        ECPluginManager.reloadPlugin(sender, FinalConsoleFilter.get().getPluginData());
    }

}
