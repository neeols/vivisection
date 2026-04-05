package com.wurtzitane.vivisection.common.command;

import com.wurtzitane.vivisection.common.chestcavity.ChestCavityEntityAccess;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityInstance;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityLockUtil;
import com.wurtzitane.vivisection.common.chestcavity.ChestCavityUtil;
import com.wurtzitane.vivisection.common.item.ChestKeyUtil;
import com.wurtzitane.vivisection.common.util.ChestCavityDebugStrings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class CCChestCavityCommand extends CommandBase {

    private static final String GET_SCORES = "getscores";
    private static final String DIAGNOSE = "diagnose";
    private static final String RESET_CHEST_CAVITY = "resetchestcavity";
    private static final String LOCK = "lock";
    private static final String UNLOCK = "unlock";
    private static final String CLEAR_LOCK = "clearlock";

    @Override
    public String getName() {
        return "chestcavity";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/chestcavity <getscores|diagnose|resetchestcavity|lock|unlock|clearlock> [entity]";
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
            requireAdmin(sender);
            ChestCavityUtil.generateChestCavityIfOpened(chestCavity);
            sender.sendMessage(new TextComponentString("Reset chest cavity for " + target.getName() + "."));
            return;
        }

        if (LOCK.equals(subcommand)) {
            requireAdmin(sender);
            handleLockCommand(sender, target);
            return;
        }

        if (UNLOCK.equals(subcommand)) {
            requireAdmin(sender);
            handleUnlockCommand(sender, target, false);
            return;
        }

        if (CLEAR_LOCK.equals(subcommand)) {
            requireAdmin(sender);
            handleUnlockCommand(sender, target, true);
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
            return getListOfStringsMatchingLastWord(args, GET_SCORES, DIAGNOSE, RESET_CHEST_CAVITY, LOCK, UNLOCK, CLEAR_LOCK);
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
        throw new CommandException("message.vivisection.command.chest_cavity.invalid_target", new Object[0]);
    }

    private void handleLockCommand(ICommandSender sender, EntityLivingBase target) {
        Entity senderEntity = sender.getCommandSenderEntity();
        if (senderEntity instanceof EntityPlayer) {
            EntityPlayer senderPlayer = (EntityPlayer) senderEntity;
            ItemStack mainHand = senderPlayer.getHeldItemMainhand();
            if (ChestKeyUtil.isChestKey(mainHand)) {
                ChestCavityLockUtil.MutationResult result =
                    ChestCavityLockUtil.applyKeyedLock(senderPlayer, target, mainHand);
                switch (result) {
                    case LOCKED:
                        sender.sendMessage(new TextComponentTranslation(
                            "message.vivisection.command.chest_cavity.lock.keyed",
                            target.getDisplayName()
                        ));
                        return;
                    case SOUL_TIE_MISMATCH:
                        sender.sendMessage(new TextComponentTranslation(
                            "message.vivisection.command.chest_cavity.lock.soul_tie_mismatch",
                            ChestKeyUtil.getSoulTiePlayerName(mainHand)
                        ));
                        return;
                    case ALREADY_LOCKED:
                        sender.sendMessage(new TextComponentTranslation(
                            "message.vivisection.command.chest_cavity.lock.already_locked",
                            target.getDisplayName()
                        ));
                        return;
                    case TARGET_UNAVAILABLE:
                        sender.sendMessage(new TextComponentTranslation("message.vivisection.command.chest_cavity.target_unavailable"));
                        return;
                    case UNSUPPORTED:
                        sender.sendMessage(new TextComponentTranslation(
                            "message.vivisection.command.chest_cavity.no_cavity",
                            target.getDisplayName()
                        ));
                        return;
                    default:
                        return;
                }
            }
        }

        ChestCavityLockUtil.MutationResult result = ChestCavityLockUtil.applyAdminLock(target);
        switch (result) {
            case LOCKED:
                sender.sendMessage(new TextComponentTranslation(
                    "message.vivisection.command.chest_cavity.lock.admin",
                    target.getDisplayName()
                ));
                return;
            case ALREADY_LOCKED:
                sender.sendMessage(new TextComponentTranslation(
                    "message.vivisection.command.chest_cavity.lock.already_locked",
                    target.getDisplayName()
                ));
                return;
            case TARGET_UNAVAILABLE:
                sender.sendMessage(new TextComponentTranslation("message.vivisection.command.chest_cavity.target_unavailable"));
                return;
            case UNSUPPORTED:
                sender.sendMessage(new TextComponentTranslation(
                    "message.vivisection.command.chest_cavity.no_cavity",
                    target.getDisplayName()
                ));
                return;
            default:
                return;
        }
    }

    private void handleUnlockCommand(ICommandSender sender, EntityLivingBase target, boolean clearLockAlias) {
        ChestCavityLockUtil.MutationResult result = ChestCavityLockUtil.clearLock(target);
        switch (result) {
            case UNLOCKED:
                sender.sendMessage(new TextComponentTranslation(
                    clearLockAlias
                        ? "message.vivisection.command.chest_cavity.clearlock.success"
                        : "message.vivisection.command.chest_cavity.unlock.success",
                    target.getDisplayName()
                ));
                return;
            case ALREADY_UNLOCKED:
                sender.sendMessage(new TextComponentTranslation(
                    "message.vivisection.command.chest_cavity.unlock.already_unlocked",
                    target.getDisplayName()
                ));
                return;
            case TARGET_UNAVAILABLE:
                sender.sendMessage(new TextComponentTranslation("message.vivisection.command.chest_cavity.target_unavailable"));
                return;
            case UNSUPPORTED:
                sender.sendMessage(new TextComponentTranslation(
                    "message.vivisection.command.chest_cavity.no_cavity",
                    target.getDisplayName()
                ));
                return;
            default:
                return;
        }
    }

    private void requireAdmin(ICommandSender sender) throws CommandException {
        if (!sender.canUseCommand(2, getName())) {
            throw new CommandException("commands.generic.permission", new Object[0]);
        }
    }
}
