package de.tradeview.client;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Enchantment argument for the client command. Since 26.4 {@link ResourceArgument} only parses for command
 * sources that are a {@link ParseContext}; NeoForge's client command source is not one, so it would fail with
 * "Invalid context". Without a parse context the enchantment is looked up in the client's registries instead.
 * Suggestions and the argument's serialized form stay those of the vanilla resource argument.
 */
record EnchantmentArgument(SerializableArgument<Holder.Reference<?>> argument)
        implements SerializableArgument.BrigadierWrapper<Holder.Reference<?>> {

    @SuppressWarnings("unchecked")
    static ArgumentType<Holder.Reference<?>> enchantment() {
        return new EnchantmentArgument(SerializableArgument.unwrapOrThrow(ResourceArgument.resource(Registries.ENCHANTMENT)));
    }

    @Override
    public Holder.Reference<?> parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        Identifier id = Identifier.read(reader);
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        var holder = connection == null ? java.util.Optional.<Holder.Reference<?>>empty()
            : connection.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .get(ResourceKey.create(Registries.ENCHANTMENT, id)).map(reference -> (Holder.Reference<?>) reference);
        if (holder.isEmpty()) {
            reader.setCursor(start);
            throw ResourceArgument.ERROR_UNKNOWN_RESOURCE.createWithContext(reader, id, Registries.ENCHANTMENT.identifier());
        }
        return holder.get();
    }

    @Override
    public <S> Holder.Reference<?> parse(StringReader reader, S source) throws CommandSyntaxException {
        return source instanceof ParseContext context ? argument.parse(reader, context) : parse(reader);
    }
}
