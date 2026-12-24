package dev.cluster;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationTargetException;
import net.minecraft.class_10042;
import net.minecraft.class_11659;

public final class ArmorTint
{
    private static boolean hooked;
    private static boolean tinted;
    
    public static class_11659 wrap(final class_11659 class_11659) {
        if (!ArmorTint.hooked) {
            ArmorTint.hooked = true;
            System.out.println("[Cluster Visuals] armor hook active");
        }
        if (!Module.HIT_COLOR.enabled || Module.HIT_COLOR.get("On armor") >= 1.0f) {
            return class_11659;
        }
        return (class_11659)proxy(class_11659, class_11659.class);
    }
    
    private static Object proxy(final Object target, final Class<?> type) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class[] { type }, (self, method, args) -> {
            if (args != null && args.length == 10 && args[1] instanceof class_10042 state && state.field_53460
                    && args[6] instanceof Integer color) {
                args = args.clone();
                args[6] = mix(color);
                if (!tinted) {
                    tinted = true;
                    System.out.println("[Cluster Visuals] armor tinted");
                }
            }
            try {
                final Object result = method.invoke(target, args);
                if (args != null && args.length == 1 && args[0] instanceof Integer && method.getReturnType().isInterface()) {
                    return proxy(result, method.getReturnType());
                }
                return result;
            } catch (final InvocationTargetException e) {
                throw e.getCause();
            }
        });
    }

    private static int mix(final int n) {
        final int color = Module.HIT_COLOR.color();
        final float max = Math.max(0.0f, Math.min(1.0f, Module.HIT_COLOR.get("Strength") * 3.0f));
        int n2 = n & 0xFF000000;
        for (int i = 0; i <= 16; i += 8) {
            final float n3 = (float)(n >> i & 0xFF);
            final float n4 = (float)(color >> i & 0xFF);
            n2 |= Math.round(n3 + (n3 * (n4 * n4 / 255.0f) / 255.0f - n3) * max) << i;
        }
        return n2;
    }
}
