package org.pqc.demo.falseNegatives;

import javax.crypto.Cipher;
import javax.crypto.KEM;
import javax.crypto.KeyGenerator;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;

/**
 * False negatives for {@code PqcMinLevel1} to {@code PqcMinLevel4}: a family name without a parameter set
 * is always rated as level 5, although the real strength depends on the key that is used with it.
 */
public class UnderestimatedSecurityLevel {

    static void aesWith128BitKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(128);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding"); // FN: rated level 5, AES-128 is level 1
        cipher.init(Cipher.ENCRYPT_MODE, keyGenerator.generateKey());
    }

    static void mlKemWith512Key() throws Exception {
        KeyPair keyPair = KeyPairGenerator.getInstance("ML-KEM-512").generateKeyPair();
        KEM kem = KEM.getInstance("ML-KEM"); // FN: rated level 5, ML-KEM-512 is level 1
        kem.newEncapsulator(keyPair.getPublic());
    }

    static void mlDsaWith44Key() throws Exception {
        KeyPair keyPair = KeyPairGenerator.getInstance("ML-DSA-44").generateKeyPair();
        Signature signature = Signature.getInstance("ML-DSA"); // FN: rated level 5, ML-DSA-44 is level 2
        signature.initSign(keyPair.getPrivate());
    }
}
