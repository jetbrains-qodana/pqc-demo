package org.pqc.demo.falseNegatives;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * False negatives: the algorithm name is not a single string literal with a statically known
 * {@code String} type by the time it reaches {@code getInstance}, so the inspections lose track of it.
 */
public class ComputedAlgorithmNames {

    enum Digest {MD5, SHA1}

    enum LegacyCipher {
        DES("DES/CBC/PKCS5Padding"),
        TRIPLE_DES("DESede/CBC/PKCS5Padding");

        final String transformation;

        LegacyCipher(String transformation) {
            this.transformation = transformation;
        }
    }

    interface DigestFactory {
        MessageDigest create(String algorithm) throws Exception;
    }

    private static String legacyCipher() {
        return "DES";
    }

    static void concatenatedNames(int keyBits, String mode) throws Exception {
        Cipher.getInstance("AES" + "/CBC/PKCS5Padding"); // FN: AES, level 5
        Cipher.getInstance("AES_" + keyBits + "/GCM/NoPadding"); // FN: AES-128/192/256, level 1/3/5
        Mac.getInstance("Hmac" + "SHA1"); // FN: HMAC-SHA1, level 1
        Cipher.getInstance(String.format("DES/%s/PKCS5Padding", mode)); // FN: DES, pre-quantum
    }

    static void namesTakenFromEnums(Digest digest) throws Exception {
        MessageDigest.getInstance(digest.name()); // FN: MD5 or SHA-1
        MessageDigest.getInstance(Digest.MD5.name()); // FN: MD5, pre-quantum
        Cipher.getInstance(LegacyCipher.DES.transformation); // FN: DES, pre-quantum
    }

    /**
     * The same values are reported as soon as they are first assigned to a local variable declared as
     * {@code String}, see {@code PQCDemo}.
     */
    static void namesWithoutDeclaredStringType(Properties configuration) throws Exception {
        Cipher.getInstance(legacyCipher()); // FN: DES, pre-quantum
        var cipher = legacyCipher();
        Cipher.getInstance(cipher); // FN: DES, pre-quantum
        MessageDigest.getInstance(configuration.getProperty("digest", "MD5")); // FN: MD5 unless configured
    }

    static void namesBehindLambdasAndMethodReferences() throws Exception {
        Supplier<String> algorithm = () -> "MD5";
        MessageDigest.getInstance(algorithm.get()); // FN: MD5, pre-quantum

        DigestFactory factory = MessageDigest::getInstance;
        factory.create("MD5"); // FN: MD5, pre-quantum
    }

    /** The algorithm is only known at run time, here: whatever the certificate was signed with. */
    static void namesFromRuntimeData(X509Certificate certificate) throws Exception {
        Signature signature = Signature.getInstance(certificate.getSigAlgName()); // FN: e.g. SHA256withRSA
        signature.initVerify(certificate.getPublicKey());
    }
}
