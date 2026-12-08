package org.pqc.demo.falseNegatives;

import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import java.security.MessageDigest;
import java.security.Signature;

/**
 * False negatives: every name below is accepted by the JDK providers, but the PQC inspections only know
 * one exact, case-sensitive spelling per algorithm and therefore report nothing.
 */
public class AlgorithmNameVariants {

    /** JCA algorithm names are case-insensitive, the inspections are not. */
    static void differentCase() throws Exception {
        MessageDigest.getInstance("md5"); // FN: MD5, pre-quantum
        Signature.getInstance("SHA256WITHRSA"); // FN: RSA, pre-quantum
        Cipher.getInstance("DESEDE/CBC/PKCS5Padding"); // FN: Triple DES, pre-quantum
        Mac.getInstance("HMACSHA1"); // FN: HMAC-SHA1, level 1
    }

    /** Aliases and object identifiers registered by the providers next to the standard name. */
    static void aliases() throws Exception {
        MessageDigest.getInstance("SHA1"); // FN: alias of SHA-1, level 1
        MessageDigest.getInstance("SHA"); // FN: alias of SHA-1, level 1
        MessageDigest.getInstance("1.3.14.3.2.26"); // FN: OID of SHA-1, level 1
        KeyAgreement.getInstance("DH"); // FN: alias of DiffieHellman, pre-quantum
        Cipher.getInstance("TripleDES"); // FN: alias of DESede, pre-quantum
        Signature.getInstance("DSA"); // FN: alias of SHA1withDSA, pre-quantum
        Signature.getInstance("1.2.840.113549.1.1.11"); // FN: OID of SHA256withRSA, pre-quantum
    }

    /** Standard names that the inspections' name patterns do not cover. */
    static void uncoveredStandardNames() throws Exception {
        // the hyphen of the digest is not allowed in the padding part of the pattern
        Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding"); // FN: RSA, pre-quantum
        Cipher.getInstance("PBEWithSHA1AndRC4_40"); // FN: RC4, pre-quantum
        Cipher.getInstance("PBEWithMD5AndTripleDES"); // FN: Triple DES, pre-quantum
        Cipher.getInstance("PBEWithHmacSHA512/256AndAES_256"); // FN: AES-256, level 5
        Signature.getInstance("MD5andSHA1withRSA"); // FN: RSA, pre-quantum
    }
}
