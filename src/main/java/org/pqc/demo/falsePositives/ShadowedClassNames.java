package org.pqc.demo.falsePositives;

import javax.crypto.*;

/**
 * False positive: {@code Cipher} is the catalogue class of this package here. A class of the own package
 * takes precedence over the on-demand import of {@code javax.crypto.*}.
 */
public class ShadowedClassNames {

    static String describeKey(SecretKey key) {
        Cipher catalogueEntry = Cipher.getInstance("DES"); // FP: DES, not javax.crypto.Cipher
        return key.getAlgorithm() + " key, to be replaced: " + catalogueEntry.name();
    }
}
