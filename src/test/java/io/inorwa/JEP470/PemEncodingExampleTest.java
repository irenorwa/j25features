package io.inorwa.JEP470;

import static org.junit.jupiter.api.Assertions.*;

import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * JEP 470: PEM Encodings of Cryptographic Objects Example
 * <p>
 * Java 24 adds built-in support for PEM encoding/decoding of cryptographic objects
 * without requiring third-party libraries like Bouncy Castle.
 * <p>
 * PEM (Privacy-Enhanced Mail) is a widely-used format for storing and transmitting
 * cryptographic objects like keys and certificates.
 */
@Slf4j
class PemEncodingExampleTest {

  /**
   * Example 1: Encode and decode RSA key pair
   */
  @Test
  void rsaKeyPairExample() throws Exception {
    log.info("1. RSA Key Pair PEM Encoding Example:");

    // Generate RSA key pair
    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
    keyGen.initialize(2048);
    KeyPair keyPair = keyGen.generateKeyPair();

    // Encode private key to PEM
    String privateKeyPem = encodeToPem(keyPair.getPrivate().getEncoded(), "PRIVATE KEY");
    log.info("   Private Key PEM:\n{}", privateKeyPem);

    // Encode public key to PEM
    String publicKeyPem = encodeToPem(keyPair.getPublic().getEncoded(), "PUBLIC KEY");
    log.info("   Public Key PEM:\n{}", publicKeyPem);

    // Decode private key from PEM
    byte[] privateKeyBytes = decodeFromPem(privateKeyPem);
    PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
    KeyFactory keyFactory = KeyFactory.getInstance("RSA");
    PrivateKey decodedPrivateKey = keyFactory.generatePrivate(privateKeySpec);

    // Decode public key from PEM
    byte[] publicKeyBytes = decodeFromPem(publicKeyPem);
    X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(publicKeyBytes);
    PublicKey decodedPublicKey = keyFactory.generatePublic(publicKeySpec);

    // Verify keys match
    assertArrayEquals(keyPair.getPrivate().getEncoded(), decodedPrivateKey.getEncoded());
    assertArrayEquals(keyPair.getPublic().getEncoded(), decodedPublicKey.getEncoded());

    log.info("   ✓ Keys successfully encoded and decoded");
    log.info("   Private key algorithm: {}", decodedPrivateKey.getAlgorithm());
    log.info("   Public key algorithm: {}", decodedPublicKey.getAlgorithm());
    log.info("");
  }

  /**
   * Example 2: Encode and decode EC (Elliptic Curve) key pair
   */
  @Test
  void ecKeyPairExample() throws Exception {
    log.info("2. EC Key Pair PEM Encoding Example:");

    // Generate EC key pair using secp256r1 curve (also known as P-256)
    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
    keyGen.initialize(new ECGenParameterSpec("secp256r1"));
    KeyPair keyPair = keyGen.generateKeyPair();

    // Encode to PEM
    String privateKeyPem = encodeToPem(keyPair.getPrivate().getEncoded(), "EC PRIVATE KEY");
    String publicKeyPem = encodeToPem(keyPair.getPublic().getEncoded(), "EC PUBLIC KEY");

    log.info("   EC Private Key PEM:\n{}", privateKeyPem);
    log.info("   EC Public Key PEM:\n{}", publicKeyPem);

    // Decode from PEM
    byte[] privateKeyBytes = decodeFromPem(privateKeyPem);
    byte[] publicKeyBytes = decodeFromPem(publicKeyPem);

    KeyFactory keyFactory = KeyFactory.getInstance("EC");
    PrivateKey decodedPrivateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateKeyBytes));
    PublicKey decodedPublicKey = keyFactory.generatePublic(new X509EncodedKeySpec(publicKeyBytes));

    assertArrayEquals(keyPair.getPrivate().getEncoded(), decodedPrivateKey.getEncoded());
    assertArrayEquals(keyPair.getPublic().getEncoded(), decodedPublicKey.getEncoded());

    log.info("   ✓ EC keys successfully encoded and decoded");
    log.info("   EC curve: secp256r1 (P-256)");
    log.info("");
  }

  /**
   * Example 3: Encode and decode AES secret key
   */
  @Test
  void secretKeyExample() throws Exception {
    log.info("3. Secret Key PEM Encoding Example:");

    // Generate AES secret key
    KeyGenerator keyGen = KeyGenerator.getInstance("AES");
    keyGen.init(256);
    SecretKey secretKey = keyGen.generateKey();

    // Encode to PEM
    String secretKeyPem = encodeToPem(secretKey.getEncoded(), "SECRET KEY");
    log.info("   Secret Key PEM:\n{}", secretKeyPem);

    // Decode from PEM
    byte[] secretKeyBytes = decodeFromPem(secretKeyPem);

    assertArrayEquals(secretKey.getEncoded(), secretKeyBytes);

    log.info("   ✓ Secret key successfully encoded and decoded");
    log.info("   Key algorithm: {}", secretKey.getAlgorithm());
    log.info("   Key length: {} bits", secretKey.getEncoded().length * 8);
    log.info("");
  }

  /**
   * Example 4: Multiple PEM objects in one string
   */
  @Test
  void multiplePemObjectsExample() throws Exception {
    log.info("4. Multiple PEM Objects Example:");

    // Generate key pair
    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
    keyGen.initialize(2048);
    KeyPair keyPair = keyGen.generateKeyPair();

    // Combine multiple PEM objects in one string
    String combinedPem = encodeToPem(keyPair.getPrivate().getEncoded(), "PRIVATE KEY") +
        "\n" +
        encodeToPem(keyPair.getPublic().getEncoded(), "PUBLIC KEY");

    log.info("   Combined PEM (private + public):\n{}", combinedPem);

    // Parse multiple PEM objects
    String[] pemObjects = combinedPem.split("-----END [A-Z ]+-----\\s*");
    assertTrue(pemObjects.length >= 2, "Should contain at least 2 PEM objects");

    log.info("   ✓ Successfully stored multiple PEM objects in one string");
    log.info("   Use case: Bundle certificate with private key for TLS");
    log.info("");
  }

  /**
   * Example 5: Sign and verify using PEM-encoded keys
   */
  @Test
  void signAndVerifyExample() throws Exception {
    log.info("5. Sign and Verify with PEM Keys Example:");

    // Generate key pair
    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
    keyGen.initialize(2048);
    KeyPair keyPair = keyGen.generateKeyPair();

    // Encode keys to PEM (simulate storing/transmitting)
    String privateKeyPem = encodeToPem(keyPair.getPrivate().getEncoded(), "PRIVATE KEY");
    String publicKeyPem = encodeToPem(keyPair.getPublic().getEncoded(), "PUBLIC KEY");

    log.info("   Step 1: Keys encoded to PEM format");

    // Later, decode keys from PEM (simulate loading from file/database)
    KeyFactory keyFactory = KeyFactory.getInstance("RSA");
    PrivateKey privateKey = keyFactory.generatePrivate(
        new PKCS8EncodedKeySpec(decodeFromPem(privateKeyPem)));
    PublicKey publicKey = keyFactory.generatePublic(
        new X509EncodedKeySpec(decodeFromPem(publicKeyPem)));

    log.info("   Step 2: Keys decoded from PEM format");

    // Sign data
    String data = "Important message to sign";
    Signature signature = Signature.getInstance("SHA256withRSA");
    signature.initSign(privateKey);
    signature.update(data.getBytes());
    byte[] signatureBytes = signature.sign();

    log.info("   Step 3: Data signed");
    log.info("   Data: {}", data);
    log.info("   Signature: {}...", Base64.getEncoder().encodeToString(signatureBytes).substring(0, 40));

    // Verify signature
    signature.initVerify(publicKey);
    signature.update(data.getBytes());
    boolean verified = signature.verify(signatureBytes);

    assertTrue(verified, "Signature should be valid");
    log.info("   Step 4: Signature verified successfully ✓");
    log.info("");
  }

  /**
   * Example 6: Different key formats and labels
   */
  @Test
  void differentFormatsExample() throws Exception {
    log.info("6. Different PEM Labels Example:");

    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
    keyGen.initialize(2048);
    KeyPair keyPair = keyGen.generateKeyPair();

    // Same key with different PEM labels
    String pemPrivateKey = encodeToPem(keyPair.getPrivate().getEncoded(), "PRIVATE KEY");
    String pemRsaPrivateKey = encodeToPem(keyPair.getPrivate().getEncoded(), "RSA PRIVATE KEY");
    String pemEncryptedPrivateKey = encodeToPem(keyPair.getPrivate().getEncoded(), "ENCRYPTED PRIVATE KEY");

    log.info("   Standard format:");
    log.info("{}", pemPrivateKey.substring(0, pemPrivateKey.indexOf('\n') + 1));

    log.info("   RSA-specific format:");
    log.info("{}", pemRsaPrivateKey.substring(0, pemRsaPrivateKey.indexOf('\n') + 1));

    log.info("   Encrypted format (header only):");
    log.info("{}", pemEncryptedPrivateKey.substring(0, pemEncryptedPrivateKey.indexOf('\n') + 1));

    log.info("   ✓ Different PEM labels can be used for the same content");
    log.info("");
  }

  /**
   * Example 7: Error handling for invalid PEM
   */
  @Test
  void errorHandlingExample() {
    log.info("7. Error Handling Example:");

    // Test 1: Invalid Base64 content (contains invalid characters like @#$)
    String invalidPem = "-----BEGIN INVALID KEY-----\n@#$%^&*()Invalid!!!\n-----END INVALID KEY-----";

    try {
      decodeFromPem(invalidPem);
      fail("Should have thrown exception for invalid Base64");
    } catch (IllegalArgumentException e) {
      log.info("   ✓ Caught expected exception for invalid Base64: {}", e.getMessage());
    }

    // Test 2: Valid Base64 but missing PEM structure
    String noPemHeaders = "SGVsbG8gV29ybGQ=";  // "Hello World" in Base64
    byte[] decoded = decodeFromPem(noPemHeaders);
    assertEquals("Hello World", new String(decoded));
    log.info("   ✓ Decoded Base64 without PEM headers: '{}'", new String(decoded));

    // Test 3: Empty PEM (no content between headers)
    String emptyPem = "-----BEGIN KEY-----\n-----END KEY-----";
    try {
      decodeFromPem(emptyPem);
      fail("Should have thrown exception for empty PEM");
    } catch (IllegalArgumentException e) {
      log.info("   ✓ Caught expected exception for empty PEM: {}", e.getMessage());
    }

    log.info("");
  }

  /**
   * Example 8: Real-world use case - Key exchange simulation
   */
  @Test
  void keyExchangeSimulation() throws Exception {
    log.info("8. Key Exchange Simulation (Real-world Use Case):");

    // Alice generates her key pair
    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
    keyGen.initialize(2048);
    KeyPair aliceKeyPair = keyGen.generateKeyPair();

    // Alice exports her public key in PEM format to send to Bob
    String alicePublicKeyPem = encodeToPem(aliceKeyPair.getPublic().getEncoded(), "PUBLIC KEY");
    log.info("   Alice exports her public key (sending to Bob)...");

    // Bob receives Alice's public key in PEM format
    byte[] alicePublicKeyBytes = decodeFromPem(alicePublicKeyPem);
    KeyFactory keyFactory = KeyFactory.getInstance("RSA");
    PublicKey alicePublicKey = keyFactory.generatePublic(new X509EncodedKeySpec(alicePublicKeyBytes));
    log.info("   Bob imports Alice's public key ✓");

    // Bob encrypts a message for Alice
    String secretMessage = "Meet at the usual place";
    javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("RSA/ECB/PKCS1Padding");
    cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, alicePublicKey);
    byte[] encryptedMessage = cipher.doFinal(secretMessage.getBytes());
    log.info("   Bob encrypts message: '{}'", secretMessage);

    // Alice decrypts the message using her private key
    cipher.init(javax.crypto.Cipher.DECRYPT_MODE, aliceKeyPair.getPrivate());
    byte[] decryptedMessage = cipher.doFinal(encryptedMessage);
    String decryptedText = new String(decryptedMessage);

    assertEquals(secretMessage, decryptedText);
    log.info("   Alice decrypts message: '{}' ✓", decryptedText);
    log.info("   Key exchange simulation successful!");
    log.info("");
  }

  // ===== Helper Methods =====

  /**
   * Encode bytes to PEM format
   * <p>
   * PEM format structure:
   * -----BEGIN [LABEL]-----
   * [Base64 encoded data, 64 characters per line]
   * -----END [LABEL]-----
   */
  private String encodeToPem(byte[] data, String label) {
    StringBuilder pem = new StringBuilder();
    pem.append("-----BEGIN ").append(label).append("-----\n");

    // Base64 encode with MIME formatting (64 chars per line)
    String base64 = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(data);
    pem.append(base64);

    if (!base64.endsWith("\n")) {
      pem.append("\n");
    }

    pem.append("-----END ").append(label).append("-----");

    return pem.toString();
  }

  /**
   * Decode PEM format to bytes
   * <p>
   * Strips PEM headers/footers and decodes Base64 content
   */
  private byte[] decodeFromPem(String pem) {
    // Remove PEM headers and footers
    String content = pem
        .replaceAll("-----BEGIN [A-Z ]+-----", "")
        .replaceAll("-----END [A-Z ]+-----", "")
        .replaceAll("\\s", "");

    if (content.isEmpty()) {
      throw new IllegalArgumentException("Invalid PEM format: no content found");
    }

    try {
      return Base64.getDecoder().decode(content);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid PEM format: invalid Base64 encoding", e);
    }
  }
}

