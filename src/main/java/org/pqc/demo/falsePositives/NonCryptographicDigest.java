package org.pqc.demo.falsePositives;

import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * False positive: MD5 is used as a plain checksum to detect changed content. Nothing is kept secret or
 * authenticated with it, so there is nothing a quantum computer could decrypt or forge later.
 */
public class NonCryptographicDigest {

    static String etag(byte[] responseBody) throws Exception {
        MessageDigest checksum = MessageDigest.getInstance("MD5"); // FP: MD5, not used for security
        return '"' + HexFormat.of().formatHex(checksum.digest(responseBody)) + '"';
    }
}
