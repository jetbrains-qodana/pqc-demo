package org.pqc.demo.falsePositives;

import java.security.MessageDigest;

/**
 * False positives: the legacy algorithm name is only mentioned in order to reject or replace it and can
 * never reach {@code getInstance}.
 */
public class RejectedAlgorithmNames {

    private static final boolean LEGACY_DIGESTS_ALLOWED = false;

    private static String requireNot(String banned, String algorithm) {
        if (banned.equalsIgnoreCase(algorithm)) {
            throw new IllegalArgumentException(banned + " is not allowed");
        }
        return algorithm;
    }

    static MessageDigest rejectedByGuard(String configured) throws Exception {
        String checked = requireNot("MD5", configured);
        return MessageDigest.getInstance(checked); // FP: MD5
    }

    static MessageDigest replacedBeforeUse(String configured) throws Exception {
        String upgraded = configured.replace("MD5", "SHA3-512");
        return MessageDigest.getInstance(upgraded); // FP: MD5
    }

    static MessageDigest onlyInDeadBranch() throws Exception {
        String algorithm = "SHA3-512";
        if (LEGACY_DIGESTS_ALLOWED) {
            algorithm = "MD5";
        }
        return MessageDigest.getInstance(algorithm); // FP: MD5 (SHA3-512 is correct)
    }
}
