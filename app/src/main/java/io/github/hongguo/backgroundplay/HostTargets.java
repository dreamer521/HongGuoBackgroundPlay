package io.github.hongguo.backgroundplay;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
final class HostTargets {
    static final String PHOENIX = "com.phoenix.read";
    static final String KYLIN = "com.kylin.read";
    static final String DRAGON = "com.dragon.read";
    static final List<String> PACKAGES = Collections.unmodifiableList(Arrays.asList(PHOENIX, KYLIN, DRAGON));
    private static final List<Long> PHOENIX_VERSIONS = Collections.singletonList(74332L);
    private static final List<Long> SHARED_VERSIONS = Collections.singletonList(74732L);

    static String resourcePackage(String str) {
        return str;
    }

    private HostTargets() {
    }

    static boolean isSupported(String str) {
        return PACKAGES.contains(str);
    }

    static boolean isShared(String str) {
        return KYLIN.equals(str) || DRAGON.equals(str);
    }

    static boolean isSupportedVersion(String str, long j) {
        if (PHOENIX.equals(str)) {
            return PHOENIX_VERSIONS.contains(Long.valueOf(j));
        }
        return isShared(str) && SHARED_VERSIONS.contains(Long.valueOf(j));
    }

    static boolean supportsListenParity(String str) {
        return PHOENIX.equals(str);
    }

    static boolean supportsComponentTrim(String str, long j) {
        return isSupportedVersion(str, j);
    }

    static String[] adGates(String str) {
        if (PHOENIX.equals(str)) {
            return new String[]{"u0", "t0", "p"};
        }
        if (KYLIN.equals(str)) {
            return new String[]{"qQ9qGgG6", "qgqG", "qGqQq"};
        }
        if (DRAGON.equals(str)) {
            return new String[]{"z0", "y0", "q"};
        }
        return new String[0];
    }

    static String sdkAdAccessClass(String str) {
        if (PHOENIX.equals(str)) {
            return "gs1.a";
        }
        if (DRAGON.equals(str)) {
            return "zw1.a";
        }
        return KYLIN.equals(str) ? "Gqg6gq.gQ96GqQQ" : "";
    }

    static String[] sdkAdGetters(String str) {
        return KYLIN.equals(str) ? new String[]{"gQ96GqQQ", "qQgGq", "g66q669"} : new String[]{"h", "l", "k"};
    }

    static String displayName(String str) {
        if (KYLIN.equals(str)) {
            return "红果免费漫剧";
        }
        if (DRAGON.equals(str)) {
            return "番茄免费小说";
        }
        return PHOENIX.equals(str) ? "红果短剧" : str;
    }
}
