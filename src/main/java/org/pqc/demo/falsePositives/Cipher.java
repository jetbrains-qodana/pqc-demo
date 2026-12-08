package org.pqc.demo.falsePositives;

/**
 * A catalogue entry that describes a cipher, e.g. for a report. It performs no cryptography and is
 * unrelated to {@link javax.crypto.Cipher}, it only shares its simple name.
 */
public class Cipher {
    private final String name;

    private Cipher(String name) {
        this.name = name;
    }

    public static Cipher getInstance(String name) {
        return new Cipher(name);
    }

    public String name() {
        return name;
    }
}
