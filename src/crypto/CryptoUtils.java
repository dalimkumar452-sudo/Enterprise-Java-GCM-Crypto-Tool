package crypto;

import exception.CryptoException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;

public class CryptoUtils {

    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;
    private static final int PBKDF2_ITERS = 120_000;
    private static final int KEY_BITS = 256;
    
    private static final byte[] MAGIC_HEADER = {'E', 'N', 'C', 'R'};
    private static final byte VERSION = 1;
    private static final SecureRandom CSPRNG = new SecureRandom();

    private static SecretKey deriveKey(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERS, KEY_BITS);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] encoded = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(encoded, "AES");
    }

    public static byte[] encrypt(byte[] plaintext, char[] password) throws CryptoException {
        try {
            byte[] salt = new byte[SALT_LEN];
            byte[] iv = new byte[IV_LEN];
            CSPRNG.nextBytes(salt);
            CSPRNG.nextBytes(iv);

            SecretKey key = deriveKey(password, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] ciphertext = cipher.doFinal(plaintext);

            ByteBuffer buffer = ByteBuffer.allocate(MAGIC_HEADER.length + 1 + 1 + 1 + salt.length + iv.length + ciphertext.length);
            buffer.put(MAGIC_HEADER);
            buffer.put(VERSION);
            buffer.put((byte) salt.length);
            buffer.put((byte) iv.length);
            buffer.put(salt);
            buffer.put(iv);
            buffer.put(ciphertext);

            return buffer.array();
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Encryption engine failure: " + e.getMessage(), e);
        }
    }

    public static byte[] decrypt(byte[] packagedPayload, char[] password) throws CryptoException {
        try {
            ByteBuffer buffer = ByteBuffer.wrap(packagedPayload);
            byte[] magic = new byte[MAGIC_HEADER.length];
            buffer.get(magic);
            
            if (!Arrays.equals(magic, MAGIC_HEADER)) {
                throw new CryptoException("Invalid payload header: Transmission data is corrupted or unrecognized.");
            }

            byte version = buffer.get();
            if (version != VERSION) {
                throw new CryptoException("Unsupported encryption layout format version: " + version);
            }

            int saltLen = Byte.toUnsignedInt(buffer.get());
            int ivLen = Byte.toUnsignedInt(buffer.get());

            byte[] salt = new byte[saltLen];
            byte[] iv = new byte[ivLen];
            buffer.get(salt);
            buffer.get(iv);

            byte[] ciphertext = new byte[buffer.remaining()];
            buffer.get(ciphertext);

            SecretKey key = deriveKey(password, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            
            return cipher.doFinal(ciphertext);
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Decryption authentication failed. The key is incorrect or data integrity was broken.", e);
        }
    }
}