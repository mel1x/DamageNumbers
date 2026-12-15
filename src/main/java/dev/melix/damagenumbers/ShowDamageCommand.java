package dev.melix.damagenumbers;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;
import java.util.function.Predicate;

final class ShowDamageCommand {
    private ShowDamageCommand() {
    }

    static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            var value = Commands.argument("value", floatArg(0.0F))
                    .executes(ShowDamageCommand::execute);
            var position = Commands.argument("position", Vec3Argument.vec3()).then(value);
            var preset = Commands.argument("presetName", stringArg()).then(position);
            var target = Commands.argument("target", EntityArgument.players()).then(preset);
            var root = Commands.literal("showDamage");
            Predicate<CommandSourceStack> modern = modernPermission();
            dispatcher.register((modern != null ? root.requires(modern)
                    : root.requires(source -> !(source.getEntity() instanceof ServerPlayer player)
                            || isOperator(source.getServer().getPlayerList(), player)))
                    .then(target));
        });
    }

    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String presetName = context.getArgument("presetName", String.class);
        Vec3 position = Vec3Argument.getVec3(context, "position");
        float value = context.getArgument("value", Float.class);
        int sent = 0;
        for (ServerPlayer player : EntityArgument.getPlayers(context, "target")) {
            ShowDamageNetworking.send(player, presetName, position, value);
            sent++;
        }
        int targetCount = sent;
        context.getSource().sendSuccess(() -> Component.literal(
                "Damage number sent to " + targetCount + " player(s)"), false);
        return sent;
    }

    // 26.4 rejects raw Brigadier types ("Invalid argument type") and wants its own wrappers; older versions lack them.
    // 26.4 rejects lambda predicates in requires(); it wants Commands.hasPermission(...). Null on older versions.
    @SuppressWarnings("unchecked")
    private static Predicate<CommandSourceStack> modernPermission() {
        try {
            Class<?> permissions = Class.forName("net.minecraft.server.permissions.Permissions");
            Class<?> check = Class.forName("net.minecraft.server.permissions.PermissionCheck");
            Class<?> permission = Class.forName("net.minecraft.server.permissions.Permission");
            Class<?> require = Class.forName("net.minecraft.server.permissions.PermissionCheck$Require");
            Object gamemaster = permissions.getField("COMMANDS_GAMEMASTER").get(null);
            Object required = require.getConstructor(permission).newInstance(gamemaster);
            return (Predicate<CommandSourceStack>) Commands.class.getMethod("hasPermission", check)
                    .invoke(null, required);
        } catch (ClassNotFoundException | NoSuchMethodException | NoSuchFieldException missing) {
            return null;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static ArgumentType<Float> floatArg(float min) {
        try {
            return (ArgumentType<Float>) Class.forName("net.minecraft.commands.arguments.FloatArgument")
                    .getMethod("floatArg", float.class).invoke(null, min);
        } catch (ClassNotFoundException missing) {
            return FloatArgumentType.floatArg(min);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static ArgumentType<String> stringArg() {
        try {
            return (ArgumentType<String>) Class.forName("net.minecraft.commands.arguments.StringArgument")
                    .getMethod("string").invoke(null);
        } catch (ClassNotFoundException missing) {
            return StringArgumentType.string();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static boolean isOperator(Object playerList, ServerPlayer player) {
        Object profile = player.getGameProfile();
        Object nameAndId = null;
        try {
            nameAndId = player.getClass().getMethod("nameAndId").invoke(player);
        } catch (ReflectiveOperationException ignored) {
        }
        for (Method method : playerList.getClass().getMethods()) {
            if (!method.getName().equals("isOp") || method.getParameterCount() != 1) {
                continue;
            }
            Class<?> parameter = method.getParameterTypes()[0];
            Object identity = parameter.isInstance(profile) ? profile
                    : parameter.isInstance(nameAndId) ? nameAndId : null;
            if (identity != null) {
                try {
                    return Boolean.TRUE.equals(method.invoke(playerList, identity));
                } catch (ReflectiveOperationException ignored) {
                }
            }
        }
        return false;
    }
}
