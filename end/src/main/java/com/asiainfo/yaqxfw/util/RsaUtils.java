package com.asiainfo.yaqxfw.util;


import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class RsaUtils {

    /**
     * 公钥解密
     *
     * @param publicKeyText
     * @param text
     * @return
     * @throws Exception
     */
    public static String decryptByPublicKey(String publicKeyText, String text) throws Exception {
        X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(Base64.decodeBase64(publicKeyText));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, publicKey);
        byte[] result = (new Base64()).decode(text);
        return new String(result);
    }

    /**
     * 私钥加密
     *
     * @param privateKeyText
     * @param text
     * @return
     * @throws Exception
     */
    public static String encryptByPrivateKey(String privateKeyText, String text) throws Exception {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKeyText));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
        byte[] result = cipher.doFinal(text.getBytes());
        return Base64.encodeBase64String(result);
    }

    /**
     * 私钥解密
     *
     * @param privateKeyText
     * @param text
     * @return
     * @throws Exception
     */
    public static String decryptByPrivateKey(String privateKeyText, String text) throws Exception {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec5 = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKeyText));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec5);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] result = cipher.doFinal(Base64.decodeBase64(text));
        return new String(result);
    }

    /**
     * 公钥加密
     *
     * @param publicKeyText
     * @param text
     * @return
     */
    public static String encryptByPublicKey(String publicKeyText, String text) throws Exception {
        X509EncodedKeySpec x509EncodedKeySpec2 = new X509EncodedKeySpec(Base64.decodeBase64(publicKeyText));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec2);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] result = cipher.doFinal(text.getBytes());
        return Base64.encodeBase64String(result);
    }

    /**
     * 构建RSA密钥对
     *
     * @return
     * @throws NoSuchAlgorithmException
     */
    public static RSAKeyPair generateKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(1024);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        RSAPublicKey rsaPublicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) keyPair.getPrivate();
        String publicKeyString = Base64.encodeBase64String(rsaPublicKey.getEncoded());
        String privateKeyString = Base64.encodeBase64String(rsaPrivateKey.getEncoded());
        RSAKeyPair rsaKeyPair = new RSAKeyPair(publicKeyString, privateKeyString);
        return rsaKeyPair;
    }


    /**
     * RSA密钥对对象
     */
    public static class RSAKeyPair {

        private String publicKey;
        private String privateKey;

        public RSAKeyPair(String publicKey, String privateKey) {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }

        public String getPublicKey() {
            return publicKey;
        }

        public String getPrivateKey() {
            return privateKey;
        }
    }

    public static void main(String[] args) throws Exception {
        /*RSAKeyPair rsaKeyPair = RsaUtils.generateKeyPair();
        System.out.println(rsaKeyPair.getPublicKey());
        System.out.println(rsaKeyPair.getPrivateKey());*/

        String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQClgZCalYmfGoODr7KJ6h6P9boC8sOd4ooT8YerHHbajF7m6Eo8tm7uykPdayndU4QXDrLKmpxfVVx2jhz6nvNQ6Hl2eLoaMcEdd/NdInwp0f4xG39J1SL0TFf9SbgmUHnL9ZDVwxhhbR6r0jOxxnPpCZ5Wr4L4vin5DZhFHoW3hQIDAQAB";
        String privateKey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAKWBkJqViZ8ag4OvsonqHo/1ugLyw53iihPxh6scdtqMXuboSjy2bu7KQ91rKd1ThBcOssqanF9VXHaOHPqe81DoeXZ4uhoxwR13810ifCnR/jEbf0nVIvRMV/1JuCZQecv1kNXDGGFtHqvSM7HGc+kJnlavgvi+KfkNmEUehbeFAgMBAAECgYA09RI6BGM2v5sZRdzQ+FKzKaNNUjR5joU0AHKys7bsE0JCjE1Ew/MXAS1Z6fJJWXHIlvFqlrI2Zu/hF3P6VWXxF2jZSuWVqFsiFrfaHsOteVkBcAGLmlKyuXbGXAHoq0QR0Xb9BrR6Nszfn+58EH+6xpSiDEzdxPnto9xNI/j2AQJBAN83bor7lB+N0HMX/uUZIsSOmf6YYPldpLOHw0oB8CLq9eKpFKGUI6DASI23ue2N//9wc/BjYMi3neXWNe44l8ECQQC90FFf5uaWbUh0fJ/crZ1xBbBxtelr8Uuju75ruWCfbKQNLqCpX1A9t9eZYHOZXuANCwlirIVbF+/NLQ/LtPDFAkEAscmt40cEMKm8mJ9JJ2KA3buTDkSCILwkXdZJhp3KjZVFaVYwl42tXvEoGLB4h6xtdSA1SAdvZA9T1WdrpyUuQQJACXuAtTPJzTYEap1XNyUNOno4SFX4JUZWqwVUC/mk1BIPWAE+UXfLgGnQwX7KB51vv/cPLvjDaLuXZT6dDWYqqQJAS/68D6jtgZKctfn3pTIIxffdAYlfh1OEE4qq/nhb3Ev1mrLSdAkMzr+s4a9QSX6GBNBv6wFUZybtZmlRAR7e3w==";

        String text = "linpeng" ;
        String textScret = RsaUtils.encryptByPublicKey(publicKey,text );
        String textDe = RsaUtils.decryptByPrivateKey(privateKey, textScret);
        System.out.println("原始内容："+text);
        System.out.println("加密过后的内容："+textScret);
        System.out.println("解密之后的内容："+textDe);
    }


}
