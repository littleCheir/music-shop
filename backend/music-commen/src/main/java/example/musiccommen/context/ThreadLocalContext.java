package example.musiccommen.context;

import java.util.HashMap;
import java.util.Map;

/**
 * 线程变量
 */
public class ThreadLocalContext {

    private static final ThreadLocal<Map<String, Long>> threadLocal =
            ThreadLocal.withInitial(HashMap::new);
    public static void setCurrentId(Long id) {
        threadLocal.get().put("id", id);
    }
    public static void setCurrentRole(Long role) {
        threadLocal.get().put("role", role);
    }

    public static Long getCurrentId() {
        return threadLocal.get().get("id");
    }

    public static Long getCurrentRole() {
        return threadLocal.get().get("role");
    }

    public static void removeCurrentId() {
        threadLocal.remove();
    }

}
