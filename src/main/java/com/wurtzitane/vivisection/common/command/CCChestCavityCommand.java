package com.wurtzitane.vivisection.common.command;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.util.ChestCavityDebugStrings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class CCChestCavityCommand extends CommandBase {

    private static final String GET_SCORES = "getscores";
    private static final String DIAGNOSE = "diagnose";
    private static final String RESET_CHEST_CAVITY = "resetchestcavity";

    @Override
    public String getName() {
        return "chestcavity";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/chestcavity <getscores|diagnose|resetchestcavity> [entity]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 1;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 1) {
            throw new WrongUsageException(getUsage(sender), new Object[0]);
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        EntityLivingBase target = resolveTarget(server, sender, args);
        ChestCavityInstance chestCavity = ChestCavityEntityAccess.getOrCreate(target);

        if (GET_SCORES.equals(subcommand)) {
            sender.sendMessage(new TextComponentString(ChestCavityDebugStrings.formatScores(chestCavity)));
            return;
        }

        if (DIAGNOSE.equals(subcommand)) {
            sender.sendMessage(new TextComponentString(ChestCavityDebugStrings.formatDiagnosis(chestCavity)));
            return;
        }

        if (RESET_CHEST_CAVITY.equals(subcommand)) {
            if (!sender.canUseCommand(2, getName())) {
                throw new CommandException("You do not have permission to reset chest cavities.", new Object[0]);
            }
            ChestCavityUtil.generateChestCavityIfOpened(chestCavity);
            sender.sendMessage(new TextComponentString(
                "Reset chest cavity for " + target.getName() + "."
            ));
            return;
        }

        throw new WrongUsageException(getUsage(sender), new Object[0]);
    }

    @Override
    public List<String> getTabCompletions(
        MinecraftServer server,
        ICommandSender sender,
        String[] args,
        @Nullable BlockPos targetPos
    ) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, GET_SCORES, DIAGNOSE, RESET_CHEST_CAVITY);
        }
        if (args.length == 2) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return Collections.emptyList();
    }

    private EntityLivingBase resolveTarget(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length >= 2) {
            return getEntity(server, sender, args[1], EntityLivingBase.class);
        }
        Entity senderEntity = sender.getCommandSenderEntity();
        if (senderEntity instanceof EntityLivingBase) {
            return (EntityLivingBase) senderEntity;
        }
        throw new WrongUsageException("A living entity target is required.", new Object[0]);
    }
}
