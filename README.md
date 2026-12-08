# PQC Demo Project

Qodana for JVM includes inspections that flag cryptographic code that should be
migrated to post-quantum cryptography (PQC).

This project is a minimal, self-contained example that exercises signatures, hashes, key agreement,
ciphers, SSL protocols, and custom providers so you can see exactly which calls each inspection level reports.

## References

- [Post-quantum cryptography (Wikipedia)](https://en.wikipedia.org/wiki/Post-quantum_cryptography)
- [NIST Post-Quantum Cryptography](https://www.nist.gov/pqc)

## Inspection levels

The inspections are grouped into five levels. Each level is cumulative — it includes
every level below it — and maps to a NIST PQC security level. Higher levels are
stricter and report more code. See [Post-quantum cryptography (PQC): Inspection groups](https://www.jetbrains.com/help/qodana/post-quantum-cryptography.html#pqc-inspection-groups) for more details.

## Configuration

One level is enabled at a time in [`qodana.yaml`](qodana.yaml). To switch levels,
change the `group` value to the level you want (`PqcMinLevel1` through
`PqcMinLevel5` or use `AllPqcInspections` to enable them all):

```yaml
version: "1.0"
profile:
  name: qodana.recommended
  inspections:
    # Choose the PQC inspection level below. Each level is cumulative and includes
    # every level below it:
    #   PqcMinLevel1 – Flag pre-quantum and legacy cryptography. This uncovers the most critical vulnerabilities.
    #   PqcMinLevel2 – Flag baseline post-quantum algorithms. Includes PqcMinLevel1.
    #   PqcMinLevel3 – Flag standard-strength post-quantum algorithms. Includes PqcMinLevel1–2.
    #   PqcMinLevel4 – Flag high-strength post-quantum algorithms. Includes PqcMinLevel1–3.
    #   PqcMinLevel5 – Flag all algorithms except those providing maximum security. Includes PqcMinLevel1-4
    #   AllPqcInspections - Enable every PQC inspection levels 1-5. Also reports compliant algorithms.
    - group: AllPqcInspections
      enabled: true
```

## Running the analysis

Run the Qodana JVM linter with Docker from the project root:

```bash
docker run --rm -it \
    -p 8080:8080 \
    -e QODANA_TOKEN="$QODANA_TOKEN" \
    -v "$(pwd)":/data/project/ \
    -v "$(pwd)/.qodana/results":/data/results \
    jetbrains/qodana-jvm:latest \
    --show-report
```

## Expected traces

File [`expected-traces/pqc-ground-truth.json`](expected-traces/pqc-ground-truth.json) contains the
ground truth for the project.

The `expectedIssues` map is keyed by inspection id and each entry lists the file and the lines
that inspection should flag:

```json
"JavaKotlinUsingCryptographySignatureRSA": [
  { "fileId": "src/main/java/org/pqc/demo/AlgorithmConstants.java", "lines": [2] },
  { "fileId": "src/main/java/org/pqc/demo/PQCDemo.java", "lines": [26] }
]
```

## Known false positives and false negatives

Two packages collect code that the PQC inspections currently get wrong. Every affected line carries an
`FP:` or `FN:` comment that says what is reported and what should be.

[`falseNegatives`](src/main/java/org/pqc/demo/falseNegatives) – cryptography that is not reported, or is
rated too leniently:

| File | What is missed |
|------|----------------|
| `AlgorithmNameVariants` | Names the JDK accepts in another spelling: different case (`md5`), aliases (`DH`, `SHA1`, `TripleDES`), OIDs, and standard names outside the name patterns (`RSA/ECB/OAEPWithSHA-256AndMGF1Padding`). |
| `ComputedAlgorithmNames` | Names that are concatenated, formatted, taken from enums, returned by a call without a declared `String` type, hidden behind lambdas or method references, or only known at run time. |
| `UncoveredApis` | APIs without an inspection: `KeyPairGenerator`, `KeyFactory`, `KeyGenerator`, `SecretKeyFactory`, `SecretKeySpec`, and TLS protocols chosen with `setEnabledProtocols` or `jdk.tls.client.protocols`. |
| `UnderestimatedSecurityLevel` | `AES`, `ML-KEM` and `ML-DSA` without a parameter set are rated as level 5, whatever key is used with them. |

[`falsePositives`](src/main/java/org/pqc/demo/falsePositives) – reports for cryptography that is not
there:

| File | What is reported by mistake |
|------|-----------------------------|
| `CollectionLookups` | A legacy name stored anywhere in a list or map, even as a key, marks every value read from it. |
| `RejectedAlgorithmNames` | A legacy name that is only mentioned to reject or replace it, or that is assigned in a dead branch. |
| `ShadowedClassNames` | A project class named `Cipher`, taken for `javax.crypto.Cipher` because of the `javax.crypto.*` import. |
| `RestrictedTlsContext` | A `TLSv1.2` context whose engine is restricted to TLS 1.3 afterwards. |
| `NonCryptographicDigest` | MD5 used as a plain checksum. |

These cases are not part of [`expected-traces/pqc-ground-truth.json`](expected-traces/pqc-ground-truth.json) yet.
