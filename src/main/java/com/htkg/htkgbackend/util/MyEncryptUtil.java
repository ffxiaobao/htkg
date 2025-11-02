package com.htkg.htkgbackend.util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.PrivilegedAction;
import java.security.SecureRandom;
import java.util.Base64;

public class MyEncryptUtil {
    private static final String base64KEY = "B1fKb6VMDKyaQ4R63cC/bQ==";
    private static final String KEY_ALGORITHM = "AES";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;

    /**
     * 生成AES密钥
     * @param keySize 密钥长度(128, 192, 256)
     * @return Base64编码的密钥
     */
    public static String generateKey(int keySize) throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(KEY_ALGORITHM);
        keyGen.init(keySize, new SecureRandom());
        SecretKey secretKey = keyGen.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    /**
     * AES加密(GCM模式)
     * @param plaintext 明文
     * @param base64Key Base64编码的密钥
     * @return Base64编码的密文(IV:密文格式)
     */
    public static String encrypt(String plaintext, String base64Key) throws Exception {
        return encrypt(plaintext, base64Key, "AES/GCM/NoPadding", null);
    }

    /**
     * AES加密(自定义模式和IV)
     * @param plaintext 明文
     * @param base64Key Base64编码的密钥
     * @param algorithm 加密算法模式
     * @param base64IV Base64编码的IV(为null时自动生成)
     * @return Base64编码的密文
     */
    public static String encrypt(String plaintext, String base64Key,
                                 String algorithm, String base64IV) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, KEY_ALGORITHM);

        Cipher cipher = Cipher.getInstance(algorithm);
        byte[] iv;

        if (base64IV != null) {
            iv = Base64.getDecoder().decode(base64IV);
        } else {
            iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);
        }

        if (algorithm.contains("GCM")) {
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);
        } else if (algorithm.contains("CBC") || algorithm.contains("CFB") ||
                algorithm.contains("OFB")) {
            javax.crypto.spec.IvParameterSpec ivSpec =
                    new javax.crypto.spec.IvParameterSpec(iv);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
        } else {
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        }

        byte[] encryptedBytes = cipher.doFinal(plaintext.getBytes("UTF-8"));

        // 对于需要IV的模式，将IV和密文拼接
        if (algorithm.contains("GCM") || algorithm.contains("CBC") ||
                algorithm.contains("CFB") || algorithm.contains("OFB")) {
            byte[] combined = new byte[iv.length + encryptedBytes.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);
            return Base64.getEncoder().encodeToString(combined);
        } else {
            return Base64.getEncoder().encodeToString(encryptedBytes);
        }
    }

    /**
     * AES解密(GCM模式)
     * @param base64Cipher Base64编码的密文
     * @param base64Key Base64编码的密钥
     * @return 解密后的明文
     */
    public static String decrypt(String base64Cipher, String base64Key) throws Exception {
        return decrypt(base64Cipher, base64Key, "AES/GCM/NoPadding");
    }

    /**
     * AES解密(GCM模式)
     * @param base64Cipher Base64编码的密文
     * @param base64Key Base64编码的密钥
     * @return 解密后的明文
     */
    public static String decrypt(String base64Cipher)  {
        try {
            return decrypt(base64Cipher, base64KEY, "AES/GCM/NoPadding");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    /**
     * AES解密(自定义模式)
     * @param base64Cipher Base64编码的密文
     * @param base64Key Base64编码的密钥
     * @param algorithm 加密算法模式
     * @return 解密后的明文
     */
    public static String decrypt(String base64Cipher, String base64Key,
                                 String algorithm) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, KEY_ALGORITHM);

        Cipher cipher = Cipher.getInstance(algorithm);
        byte[] combined = Base64.getDecoder().decode(base64Cipher);

        if (algorithm.contains("GCM")) {
            byte[] iv = new byte[IV_LENGTH];
            byte[] encryptedBytes = new byte[combined.length - IV_LENGTH];
            System.arraycopy(combined, 0, iv, 0, IV_LENGTH);
            System.arraycopy(combined, IV_LENGTH, encryptedBytes, 0, encryptedBytes.length);

            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes, "UTF-8");
        } else if (algorithm.contains("CBC") || algorithm.contains("CFB") ||
                algorithm.contains("OFB")) {
            byte[] iv = new byte[16];
            byte[] encryptedBytes = new byte[combined.length - 16];
            System.arraycopy(combined, 0, iv, 0, 16);
            System.arraycopy(combined, 16, encryptedBytes, 0, encryptedBytes.length);

            javax.crypto.spec.IvParameterSpec ivSpec =
                    new javax.crypto.spec.IvParameterSpec(iv);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes, "UTF-8");
        } else {
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decryptedBytes = cipher.doFinal(combined);
            return new String(decryptedBytes, "UTF-8");
        }
    }

    /**
     * 验证密钥格式
     * @param base64Key Base64编码的密钥
     * @return 是否有效
     */
    public static boolean isValidKey(String base64Key) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            int keyLength = keyBytes.length * 8;
            return keyLength == 128 || keyLength == 192 || keyLength == 256;
        } catch (Exception e) {
            return false;
        }
    }

//    public static void main(String[] args) throws Exception{
//
//        //3kFgONOJNEdCswpYIGttqlmBOaNjpo9RvcLozq3rBuxqVBa4
//        String decrypt = MyEncryptUtil.decrypt("3kFgONOJNEdCswpYIGttqlmBOaNjpo9RvcLozq3rBuxqVBa4", base64KEY);
//        System.out.println(decrypt);
//    }
}