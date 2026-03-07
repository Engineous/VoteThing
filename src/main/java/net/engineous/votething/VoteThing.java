package net.engineous.votething;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.ThreadLocalRandom;

public final class VoteThing extends JavaPlugin {
    private static final int MIN_CREDITS = 5, MAX_CREDITS = 150;
    private static final String VOTE_THANK_YOU_MESSAGE = "Thank you for voting on <aqua>{service}</aqua>! You have been given <aqua>{credits}</aqua>.";
    private static final String VOTE_SERVICELESS_THANK_YOU_MESSAGE = "Thank you for voting! You have been given <aqua>{credits}</aqua>.";

    /**
     * Award a random number of credits to the given player and return the amount awarded.
     */
    private int awardRandomCredits(@NonNull Player player) {
        int credits = ThreadLocalRandom.current().nextInt(MIN_CREDITS, MAX_CREDITS + 1);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "acredits give " + player.getName() + " " + credits);
        return credits;
    }

    private static String formatCredits(int credits) {
        return credits + " credit" + (credits == 1 ? "" : "s");
    }

    private void sendThankYouMessage(Player player, int credits, String service) {
        boolean serviceless = service == null || service.isEmpty();
        String msgTemplate = serviceless ? VOTE_SERVICELESS_THANK_YOU_MESSAGE : VOTE_THANK_YOU_MESSAGE;
        String message = msgTemplate
                .replace("{service}", serviceless ? "" : service)
                .replace("{credits}", formatCredits(credits));

        player.sendMessage(MiniMessage.miniMessage().deserialize(message));
    }

    @Override
    public void onEnable() {
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands ->
                commands.registrar().register(
                        Commands.literal("votething")
                                .requires(sender -> sender.getSender().hasPermission("votething.command"))
                                .then(Commands.argument("target", ArgumentTypes.player())
                                        .executes(ctx -> {
                                            final Player player = ctx.getArgument("target", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource()).getFirst();
                                            final CommandSender sender = ctx.getSource().getSender();

                                            int credits = awardRandomCredits(player);
                                            sendThankYouMessage(player, credits, null);

                                            sender.sendMessage("Gave " + player.getName() + " " + formatCredits(credits) + " for voting");
                                            return Command.SINGLE_SUCCESS;
                                        })
                                        .then(Commands.argument("service", StringArgumentType.greedyString())
                                                .executes(ctx -> {
                                                    final Player player = ctx.getArgument("target", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource()).getFirst();
                                                    final CommandSender sender = ctx.getSource().getSender();
                                                    final String service = ctx.getArgument("service", String.class);

                                                    int credits = awardRandomCredits(player);
                                                    sendThankYouMessage(player, credits, service);

                                                    sender.sendMessage("Gave " + player.getName() + " " + formatCredits(credits) + " for voting on " + service);
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                        )
                                ).build()
                )
        );
    }
}
