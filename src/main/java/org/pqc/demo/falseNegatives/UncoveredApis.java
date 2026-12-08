package org.pqc.demo.falseNegatives;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;

/**
 * False negatives: cryptography that never passes through one of the {@code getInstance} methods the
 * inspections watch (Signature, MessageDigest, Mac, Cipher, KeyAgreement, KEM, KDF and SSLContext).
 */
public class UncoveredApis {

    static void keyMaterial(byte[] rawKey) throws Exception {
        KeyPairGenerator.getInstance("RSA").generateKeyPair(); // FN: RSA, pre-quantum
        KeyPairGenerator.getInstance("EC"); // FN: elliptic curves, pre-quantum
        KeyFactory.getInstance("DSA"); // FN: DSA, pre-quantum
        KeyGenerator.getInstance("DES"); // FN: DES, pre-quantum
        new SecretKeySpec(rawKey, "DES"); // FN: DES, pre-quantum
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1"); // FN: HMAC-SHA1, level 1
    }

    /**
     * {@code SSLContext.getInstance} only picks the defaults. The protocols that are really negotiated are
     * chosen later, and neither of these ways to choose them is inspected.
     */
    static void tlsProtocols() throws Exception {
        SSLContext context = SSLContext.getInstance("TLSv1.3"); // compliant
        context.init(null, null, null);
        SSLEngine engine = context.createSSLEngine();
        engine.setEnabledProtocols(new String[]{"TLSv1.1"}); // FN: TLS 1.1, pre-quantum

        System.setProperty("jdk.tls.client.protocols", "TLSv1.1,TLSv1.2"); // FN: TLS 1.1 and 1.2, pre-quantum
    }
}
