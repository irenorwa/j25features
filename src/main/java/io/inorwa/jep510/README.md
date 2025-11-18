# JEP 510: Key Derivation Function API Demo

This demo showcases the new Key Derivation Function (KDF) API introduced in Java 25.

## Overview

Key Derivation Functions (KDFs) are cryptographic algorithms that derive one or more secret keys from a secret value. They are essential for:

- **Password-based encryption**: Converting passwords into cryptographic keys
- **Key stretching**: Making brute-force attacks on passwords more difficult
- **Key derivation**: Deriving multiple keys from a single master key
- **Key agreement protocols**: Deriving shared secrets in protocols like TLS

## Examples Included

### 1. PBKDF2 (Password-Based Key Derivation Function 2)
- Most commonly used for password hashing and password-based encryption
- Configurable iteration count for computational cost
- OWASP recommends at least 100,000 iterations

### 2. HKDF Extract-and-Expand
- HMAC-based Key Derivation Function
- Used in modern protocols like TLS 1.3
- Two-phase operation: Extract (generate pseudorandom key) and Expand (derive keys)

### 3. HKDF Expand-Only
- When you already have a pseudorandom key
- More efficient for deriving multiple keys from a master key

### 4. Multiple Keys from Master Key
- Demonstrates deriving encryption key, MAC key, and IV from one master key
- Common pattern in cryptographic systems

### 5. Comparing KDF Algorithms
- Performance comparison between PBKDF2 and HKDF
- Guidance on when to use each algorithm

## KDF Algorithm Selection Guide

| Algorithm | Best Use Case | Pros | Cons |
|-----------|---------------|------|------|
| **PBKDF2** | Password hashing (legacy systems) | Widely supported, proven | Vulnerable to GPU/ASIC attacks |
| **HKDF** | Key derivation in protocols (TLS, IPsec) | Fast, flexible, well-studied | Not suitable for password hashing alone |
| **bcrypt** | Password hashing (better than PBKDF2) | Memory-hard, resistant to GPU | Slower than PBKDF2 |
| **scrypt** | Password hashing | Memory-hard, customizable | More complex configuration |
| **Argon2** | Password hashing (best choice) | Memory-hard, won Password Hashing Competition | Newer, less widely adopted |

## Security Best Practices

1. **Always use random, unique salts** for each password
2. **PBKDF2**: Use at least 100,000 iterations (OWASP 2023 recommendation)
3. **For new systems**: Prefer Argon2 over PBKDF2
4. **Never use a KDF without a salt**
5. **Use HKDF for key derivation**, not password hashing
6. **Store the salt** with the derived key
7. **Use appropriate key lengths**: 256 bits for AES-256
8. **Regularly review and increase iteration counts** as computing power grows

## Running the Demo

```bash
# Compile
./gradlew compileJava

# Run the demo
./gradlew run --args="io.inorwa.jep510.KeyDerivationFunctionDemo"
```

## API Usage Examples

### PBKDF2 Example
```java
SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, keyLength);
SecretKey key = factory.generateSecret(spec);
```

### HKDF Extract-and-Expand Example
```java
KDF kdf = KDF.getInstance("HKDF-SHA256");
AlgorithmParameterSpec params = HKDFParameterSpec.ofExtract()
    .addIKM(inputKeyMaterial)
    .addSalt(salt)
    .thenExpand(info, outputLength);
SecretKey derivedKey = kdf.deriveKey("AES", params);
```

### HKDF Expand-Only Example
```java
KDF kdf = KDF.getInstance("HKDF-SHA256");
SecretKey prk = new SecretKeySpec(pseudoRandomKey, "Generic");
AlgorithmParameterSpec params = HKDFParameterSpec.expandOnly(prk, info, outputLength);
SecretKey derivedKey = kdf.deriveKey("AES", params);
```

## References

- [JEP 510: Key Derivation Function API](https://openjdk.org/jeps/510)
- [RFC 5869: HMAC-based Extract-and-Expand Key Derivation Function (HKDF)](https://tools.ietf.org/html/rfc5869)
- [RFC 8018: PKCS #5: Password-Based Cryptography Specification Version 2.1](https://tools.ietf.org/html/rfc8018)
- [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)

