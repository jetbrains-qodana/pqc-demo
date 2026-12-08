package org.pqc.demo.falsePositives;

import java.security.MessageDigest;
import java.util.List;
import java.util.Map;

/**
 * False positives: a collection that contains a legacy algorithm name anywhere - even only as a map
 * key - marks everything read from it as that algorithm.
 */
public class CollectionLookups {

    static MessageDigest mostPreferredDigest() throws Exception {
        List<String> digestsByPreference = List.of("SHA3-512", "MD5");
        String mostPreferred = digestsByPreference.get(0); // always SHA3-512
        return MessageDigest.getInstance(mostPreferred); // FP: MD5 (SHA3-512 is correct)
    }

    static MessageDigest replacementForMd5() throws Exception {
        Map<String, String> replacements = Map.of("MD5", "SHA3-512");
        String replacement = replacements.get("MD5"); // always SHA3-512
        return MessageDigest.getInstance(replacement); // FP: MD5 (SHA3-512 is correct)
    }
}
