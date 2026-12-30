package com.gunmu.northeast_china_delight.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 属性修饰符的收敛层。 1.20.1 的 {@code AttributeModifier} 认 UUID（
 * {@code new AttributeModifier(UUID, String, double, Operation)}）， 1.21 起改成认
 * {@code ResourceLocation}。这里把「拿 id 换算 / 构造 / 查询 / 摘除 / 取值」收成一套调用， UUID 用名字派生（同名 id 永远得到同一
 * 个 UUID，跨存档稳定）。
 */
public final class DdAttributes {

    private static final Map<ResourceLocation, UUID> UUID_CACHE = new ConcurrentHashMap<>();

    private static UUID uuidOf(ResourceLocation id) {
        return UUID_CACHE.computeIfAbsent(id,
                location -> UUID.nameUUIDFromBytes(location.toString().getBytes(StandardCharsets.UTF_8)));
    }

    private DdAttributes() {
    }

    /** 乘法基值运算：1.20.1 叫 MULTIPLY_BASE，1.20.5 起改叫 ADD_MULTIPLIED_BASE */
    public static final AttributeModifier.Operation OP_MULTIPLY_BASE = AttributeModifier.Operation.MULTIPLY_BASE;

    /** 造一个修饰符 */
    public static AttributeModifier create(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        return new AttributeModifier(uuidOf(id), id.toString(), amount, operation);
    }

    public static AttributeModifier get(AttributeInstance instance, ResourceLocation id) {
        return instance.getModifier(uuidOf(id));
    }

    public static void remove(AttributeInstance instance, ResourceLocation id) {
        instance.removeModifier(uuidOf(id));
    }

    public static double amount(AttributeModifier modifier) {
        return modifier.getAmount();
    }
}
