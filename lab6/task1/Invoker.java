import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class Invoker {

    public static void invokeAnnotatedProtectedAndPrivate(Object target) {
        Class<?> clazz = target.getClass();
        Method[] methods = clazz.getDeclaredMethods();

        for (Method method : methods) {
            // Интересуют только защищённые и приватные методы
            int mod = method.getModifiers();
            if (!(Modifier.isProtected(mod) || Modifier.isPrivate(mod))) {
                continue;
            }

            Repeat repeat = method.getAnnotation(Repeat.class);
            if (repeat == null) {
                continue;
            }

            method.setAccessible(true);

            Class<?>[] paramTypes = method.getParameterTypes();
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                args[i] = defaultValue(paramTypes[i], i);
            }
            for (int i = 0; i < repeat.times(); i++) {
                try {
                    System.out.print("[вызов #" + (i + 1) + "/" + repeat.times() + "] ");
                    method.invoke(target, args);
                } catch (Exception e) {
                    System.out.println("Ошибка при вызове " + method.getName() + ": " + e.getMessage());
                }
            }
            System.out.println();
        }
    }

    private static Object defaultValue(Class<?> type, int index) {
        if (type == int.class || type == Integer.class) {
            return 10 + index;
        } else if (type == long.class || type == Long.class) {
            return 100L + index;
        } else if (type == double.class || type == Double.class) {
            return 1.5 + index;
        } else if (type == float.class || type == Float.class) {
            return 2.5f + index;
        } else if (type == boolean.class || type == Boolean.class) {
            return true;
        } else if (type == char.class || type == Character.class) {
            return 'A';
        } else if (type == String.class) {
            return "аргумент" + (index + 1);
        } else {
            return null;
        }
    }

    public static void main(String[] args) {
        MyClass obj = new MyClass();
        invokeAnnotatedProtectedAndPrivate(obj);
    }
}