package service;

import crypto.CryptoUtils;
import exception.CryptoException;
import java.io.File;
import java.nio.file.Files;

public class FileEncryptionService {

    public static File encryptFile(File sourceFile, char[] password) throws CryptoException {
        try {
            byte[] fileBytes = Files.readAllBytes(sourceFile.toPath());
            byte[] encryptedBytes = CryptoUtils.encrypt(fileBytes, password);
            
            File targetFile = new File(sourceFile.getAbsolutePath() + ".enc");
            Files.write(targetFile.toPath(), encryptedBytes);
            return targetFile;
        } catch (Exception e) {
            throw new CryptoException("Failed to complete file system encryption: " + e.getMessage(), e);
        }
    }

    public static File decryptFile(File sourceFile, char[] password) throws CryptoException {
        try {
            byte[] encryptedBytes = Files.readAllBytes(sourceFile.toPath());
            byte[] decryptedBytes = CryptoUtils.decrypt(encryptedBytes, password);

            String outPath = sourceFile.getAbsolutePath();
            if (outPath.endsWith(".enc")) {
                outPath = outPath.substring(0, outPath.length() - 4);
                if (!outPath.contains(".dec")) {
                    int dotIdx = outPath.lastIndexOf('.');
                    if (dotIdx != -1) {
                        outPath = outPath.substring(0, dotIdx) + ".dec" + outPath.substring(dotIdx);
                    } else {
                        outPath += ".dec";
                    }
                }
            } else {
                outPath += ".dec";
            }

            File targetFile = new File(outPath);
            Files.write(targetFile.toPath(), decryptedBytes);
            return targetFile;
        } catch (Exception e) {
            throw new CryptoException("Failed to complete file system decryption: " + e.getMessage(), e);
        }
    }
}