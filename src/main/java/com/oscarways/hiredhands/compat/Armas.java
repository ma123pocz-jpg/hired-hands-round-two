package com.oscarways.hiredhands.compat;

import java.lang.reflect.Method;
import java.util.function.Supplier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Armas de TaCZ por reflexión, para que TaCZ sea opcional. Si algo falla, no dispara. */
public final class Armas {
    private Armas() {}

    private static final String API = "com.tacz.guns.api.";

    private static Object llamar(String clase, String metodo, Object objetivo, Object... args) {
        try {
            for (Method m : Class.forName(API + clase).getMethods()) {
                if (m.getName().equals(metodo) && m.getParameterCount() == args.length) {
                    return m.invoke(objetivo, args);
                }
            }
        } catch (ReflectiveOperationException | IllegalArgumentException e) {
            com.mojang.logging.LogUtils.getLogger().debug("TaCZ: {}", metodo, e);
        }
        return null;
    }

    private static Object arma(ItemStack item) {
        if (!net.neoforged.fml.ModList.get().isLoaded("tacz") || item.isEmpty()) return null;
        return llamar("item.IGun", "getIGunOrNull", null, item);
    }

    public static boolean esArma(ItemStack item) {
        return arma(item) != null;
    }

    private static Object tirador(LivingEntity mob) {
        return llamar("entity.IGunOperator", "fromLivingEntity", null, mob);
    }

    public static void desenfundar(LivingEntity mob) {
        Object op = tirador(mob);
        if (op == null) return;
        llamar("entity.IGunOperator", "initialData", op);
        Supplier<ItemStack> mano = mob::getMainHandItem;
        llamar("entity.IGunOperator", "draw", op, mano);
    }

    public static void apuntar(LivingEntity mob, boolean si) {
        Object op = tirador(mob);
        if (op != null) llamar("entity.IGunOperator", "aim", op, si);
    }

    /** Devuelve el nombre del resultado de TaCZ (SUCCESS, NO_AMMO...). */
    public static String disparar(LivingEntity mob) {
        Object op = tirador(mob);
        if (op == null) return "UNKNOWN_FAIL";
        Supplier<Float> pitch = mob::getXRot;
        Supplier<Float> yaw = mob::getYHeadRot;
        try {
            Method m = Class.forName(API + "entity.IGunOperator").getMethod("shoot", Supplier.class, Supplier.class);
            return ((Enum<?>) m.invoke(op, pitch, yaw)).name();
        } catch (ReflectiveOperationException e) {
            return "UNKNOWN_FAIL";
        }
    }

    public static void cerrojo(LivingEntity mob) {
        Object op = tirador(mob);
        if (op != null) llamar("entity.IGunOperator", "bolt", op);
    }

    public static boolean esMunicion(ItemStack arma, ItemStack municion) {
        if (municion.isEmpty()) return false;
        Object ammo = llamar("item.IAmmo", "getIAmmoOrNull", null, municion);
        return ammo != null && Boolean.TRUE.equals(llamar("item.IAmmo", "isAmmoOfGun", ammo, arma, municion));
    }

    /** Carga una sola bala: así nunca se supera la capacidad del cargador. */
    public static void cargarUna(ItemStack item) {
        Object arma = arma(item);
        if (arma != null) llamar("item.IGun", "setCurrentAmmoCount", arma, item, 1);
    }
}
