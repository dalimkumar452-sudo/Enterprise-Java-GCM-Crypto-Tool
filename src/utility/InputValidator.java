package utility;

import exception.CryptoException;
import java.io.File;

public class InputValidator {

    public static void validateText(String text, String identifier) throws CryptoException {
        if (text == null || text.strip().isEmpty()) {
            throw new CryptoException("Input verification error: " + identifier + " cannot be blank.");
        }
    }

    public static void validatePassword(char[] password) throws CryptoException {
        if (password == null || password.length == 0) {
            throw new CryptoException("Credential policy error: Passphrase field cannot be blank.");
        }
    }

    public static void validateFile(File file) throws CryptoException {
        if (file == null || !file.exists() || !file.isFile()) {
            throw new CryptoException("File system IO error: Selected resource target is inaccessible or invalid.");
        }
    }
}