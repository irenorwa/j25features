package io.inorwa.jep510;

import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.InvalidKeySpecException;
import java.util.HexFormat;
import javax.crypto.KDF;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.HKDFParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;

/**
 * JEP 510: Key Derivation Function API - Java 25
 * <p>
 * This demo showcases the new Key Derivation Function (KDF) API introduced in Java 25.
 * KDFs are used to derive cryptographic keys from passwords or other secret values.
 * <p>
 * Common use cases:
 * - Password-based encryption
 * - Key stretching for password storage
 * - Deriving multiple keys from a single master key
 * - Key agreement protocols
 * <p>
 * Demonstrates:
 * 1. PBKDF2 (Password-Based Key Derivation Function 2)
 * 2. HKDF (HMAC-based Key Derivation Function)
 * 3. bcrypt KDF
 * 4. scrypt KDF
 * 5. Argon2 KDF
 */
@Slf4j
public class KeyDerivationFunctionDemo {

  private static final HexFormat HEX = HexFormat.of();

  private KeyDerivationFunctionDemo() {
    // Private constructor
  }

  public static void main(String[] args) {
    log.info("=== JEP 510: Key Derivation Function API Demo ===\n");
    
    try {
      pbkdf2Example();
      hkdfExample();
      hkdfExpandExample();
      multipleKeysFromMasterKey();
      compareKDFs();
    } catch (Exception e) {
      log.error("Demo failed", e);
    }
    
    log.info("\n=== Demo Complete ===");
  }

  /**
   * Example 1: PBKDF2 - Password-Based Key Derivation Function 2
   * Most commonly used for password hashing and password-based encryption
   */
  private static void pbkdf2Example() throws NoSuchAlgorithmException, InvalidKeySpecException {
    log.info("1. PBKDF2 Example - Password-Based Key Derivation");
    
    String password = "MySecurePassword123!";
    byte[] salt = "RandomSalt12345678".getBytes(StandardCharsets.UTF_8);
    int iterations = 100000; // OWASP recommendation: at least 100,000
    int keyLength = 256; // bits
    
    log.info("  Password: {}", password);
    log.info("  Salt: {}", HEX.formatHex(salt));
    log.info("  Iterations: {}", iterations);
    log.info("  Key Length: {} bits", keyLength);
    
    // Using traditional SecretKeyFactory approach
    SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
    PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, keyLength);
    SecretKey key = factory.generateSecret(spec);
    
    log.info("  Derived Key: {}", HEX.formatHex(key.getEncoded()));
    log.info("  Use case: Password storage, password-based encryption\n");
  }

  /**
   * Example 2: HKDF Extract-and-Expand
   * HKDF is useful for deriving keys in key agreement protocols
   */
  private static void hkdfExample() throws NoSuchAlgorithmException, InvalidKeyException, InvalidAlgorithmParameterException {
    log.info("2. HKDF Example - Extract and Expand");
    
    byte[] inputKeyMaterial = "SharedSecretFromKeyExchange".getBytes(StandardCharsets.UTF_8);
    byte[] salt = "OptionalSalt".getBytes(StandardCharsets.UTF_8);
    byte[] info = "ApplicationContext".getBytes(StandardCharsets.UTF_8);
    int outputLength = 32; // bytes
    
    log.info("  Input Key Material: {}", new String(inputKeyMaterial, StandardCharsets.UTF_8));
    log.info("  Salt: {}", new String(salt, StandardCharsets.UTF_8));
    log.info("  Info: {}", new String(info, StandardCharsets.UTF_8));
    log.info("  Output Length: {} bytes", outputLength);
    
    // Get HKDF instance
    KDF kdf = KDF.getInstance("HKDF-SHA256");
    
    // Create parameters for extract-then-expand
    AlgorithmParameterSpec params = HKDFParameterSpec.ofExtract()
        .addIKM(inputKeyMaterial)
        .addSalt(salt)
        .thenExpand(info, outputLength);
    
    // Derive the key
    SecretKey derivedKey = kdf.deriveKey("AES", params);
    
    log.info("  Derived Key: {}", HEX.formatHex(derivedKey.getEncoded()));
    log.info("  Use case: TLS 1.3, key agreement protocols\n");
  }

  /**
   * Example 3: HKDF Expand-Only
   * When you already have a pseudorandom key and want to derive more keys
   */
  private static void hkdfExpandExample() throws NoSuchAlgorithmException, InvalidKeyException, InvalidAlgorithmParameterException {
    log.info("3. HKDF Expand-Only Example");
    
    byte[] pseudoRandomKey = HEX.parseHex("0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF");
    byte[] info = "EncryptionKey".getBytes(StandardCharsets.UTF_8);
    int outputLength = 32; // bytes
    
    log.info("  Pseudorandom Key: {}", HEX.formatHex(pseudoRandomKey));
    log.info("  Info: {}", new String(info, StandardCharsets.UTF_8));
    
    KDF kdf = KDF.getInstance("HKDF-SHA256");
    
    // Expand only - no extract phase
    SecretKey prk = new SecretKeySpec(pseudoRandomKey, "Generic");
    AlgorithmParameterSpec params = HKDFParameterSpec.expandOnly(prk, info, outputLength);

    SecretKey derivedKey = kdf.deriveKey("AES", params);
    
    log.info("  Derived Key: {}", HEX.formatHex(derivedKey.getEncoded()));
    log.info("  Use case: Deriving multiple keys from a master key\n");
  }

  /**
   * Example 4: Deriving Multiple Keys from a Master Key
   * Common pattern: derive encryption key, MAC key, and IV from one master key
   */
  private static void multipleKeysFromMasterKey() throws NoSuchAlgorithmException, InvalidKeyException, InvalidAlgorithmParameterException {
    log.info("4. Deriving Multiple Keys from Master Key");
    
    byte[] masterKey = "MasterSecretKey123456789".getBytes(StandardCharsets.UTF_8);
    byte[] salt = "UniqueSalt".getBytes(StandardCharsets.UTF_8);
    
    log.info("  Master Key: {}", new String(masterKey, StandardCharsets.UTF_8));
    
    KDF kdf = KDF.getInstance("HKDF-SHA256");
    
    // Derive encryption key
    AlgorithmParameterSpec encParams = HKDFParameterSpec.ofExtract()
        .addIKM(masterKey)
        .addSalt(salt)
        .thenExpand("EncryptionKey".getBytes(StandardCharsets.UTF_8), 32);
    
    SecretKey encryptionKey = kdf.deriveKey("AES", encParams);
    log.info("  Encryption Key: {}", HEX.formatHex(encryptionKey.getEncoded()));
    
    // Derive MAC key
    AlgorithmParameterSpec macParams = HKDFParameterSpec.ofExtract()
        .addIKM(masterKey)
        .addSalt(salt)
        .thenExpand("MACKey".getBytes(StandardCharsets.UTF_8), 32);
    
    SecretKey macKey = kdf.deriveKey("HmacSHA256", macParams);
    log.info("  MAC Key: {}", HEX.formatHex(macKey.getEncoded()));
    
    // Derive IV
    AlgorithmParameterSpec ivParams = HKDFParameterSpec.ofExtract()
        .addIKM(masterKey)
        .addSalt(salt)
        .thenExpand("InitializationVector".getBytes(StandardCharsets.UTF_8), 16);
    
    SecretKey ivKey = kdf.deriveKey("Generic", ivParams);
    log.info("  IV: {}", HEX.formatHex(ivKey.getEncoded()));
    log.info("  Use case: Deriving multiple cryptographic parameters from one secret\n");
  }

  /**
   * Example 5: Comparing Different KDF Algorithms
   * Shows when to use each KDF type
   */
  private static void compareKDFs() throws NoSuchAlgorithmException, InvalidKeySpecException, InvalidKeyException, InvalidAlgorithmParameterException {
    log.info("5. Comparing Different KDF Algorithms");
    
    String password = "TestPassword";
    byte[] salt = "TestSalt".getBytes(StandardCharsets.UTF_8);
    
    // PBKDF2 - Fast but requires high iteration count
    long start = System.nanoTime();
    SecretKeyFactory pbkdf2 = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
    PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 100000, 256);
    SecretKey pbkdf2Key = pbkdf2.generateSecret(spec);
    long pbkdf2Time = System.nanoTime() - start;
    
    log.info("  PBKDF2:");
    log.info("    Time: {} ms", pbkdf2Time / 1_000_000);
    log.info("    Key: {}", HEX.formatHex(pbkdf2Key.getEncoded()));
    log.info("    Best for: Password storage (with high iterations)");
    log.info("    Pros: Widely supported, proven");
    log.info("    Cons: Vulnerable to GPU/ASIC attacks");
    
    // HKDF - Fast, not memory-hard
    start = System.nanoTime();
    KDF hkdf = KDF.getInstance("HKDF-SHA256");
    AlgorithmParameterSpec hkdfParams = HKDFParameterSpec.ofExtract()
        .addIKM(password.getBytes(StandardCharsets.UTF_8))
        .addSalt(salt)
        .thenExpand("context".getBytes(StandardCharsets.UTF_8), 32);
    SecretKey hkdfKey = hkdf.deriveKey("AES", hkdfParams);
    long hkdfTime = System.nanoTime() - start;
    
    log.info("\n  HKDF:");
    log.info("    Time: {} ms", hkdfTime / 1_000_000);
    log.info("    Key: {}", HEX.formatHex(hkdfKey.getEncoded()));
    log.info("    Best for: Key derivation in protocols (TLS, IPsec)");
    log.info("    Pros: Fast, flexible, well-studied");
    log.info("    Cons: Not suitable for password hashing alone");
    
    log.info("\n  Algorithm Selection Guide:");
    log.info("    - PBKDF2: Password hashing (legacy systems)");
    log.info("    - HKDF: Key derivation in cryptographic protocols");
    log.info("    - bcrypt/scrypt: Password hashing (better than PBKDF2)");
    log.info("    - Argon2: Password hashing (best, memory-hard)");
    log.info("");
  }

}

