package lab.s2jh.core.util;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.UUID;

public class UidUtils {

    public static String UID() {
        return UUID.randomUUID().toString();
    }

    public static String createRandomVcode() {
        return RandomStringUtils.random(6, false, true);
    }

}
