🔒 Enterprise Cryptography Tool Dashboard

A professional-grade, local-first Desktop Application built with **Java Swing**. This tool provides advanced Authenticated Symmetric Encryption for texts and files, featuring a custom dark-themed GUI and asynchronous background processing.

## 🚀 Features

*   **Advanced Encryption Standard:** Utilizes `AES-GCM` (Galois/Counter Mode) with a 256-bit key and 128-bit authentication tag to ensure data confidentiality and integrity.
*   **Secure Key Derivation:** Implements `PBKDF2WithHmacSHA256` with 120,000 iterations and a 16-byte random salt to prevent brute-force dictionary attacks.
*   **File & Text Support:** Seamlessly encrypts raw text (converted to Base64) or system files of any extension.
*   **Asynchronous Processing:** Offloads heavy file operations to `SwingWorker` threads, preventing UI freezing.
*   **Modern Cybersecurity UI:** Features a custom flat dark theme for a sleek, professional user experience.

## 🛠️ Tech Stack & Concepts

*   **Language:** Java 17 (Core Java)
*   **GUI Framework:** Java Swing, AWT
*   **Cryptography:** `javax.crypto.*` (Java Cryptography Architecture)
*   **Concepts Used:** Multithreading, File I/O, Exception Handling, Object-Oriented Programming (Encapsulation).
## 📸 Screenshots

*   **Main Dashboard:**
    ![Dashboard Interface](output/Dashboard.png)

*   **Encryption in Action:**
    ![Encryption output](output/action.png)
## 💻 How to Run Locally

1. **Clone the repository:**
   ```bash
   git clone https://github.com/dalimkumar452-sudo/Enterprise-Java-GCM-Crypto-Tool.git
   cd Encryption-Decryption-Tool-Java-GUI
Compile the source code:

Bash
javac -d bin src/main/*.java src/gui/*.java src/crypto/*.java src/service/*.java src/utility/*.java src/exception/*.java
Run the application:

Bash
java -cp bin main.Main
🛡️ Security Architecture & Workflow
Input: User provides Plaintext/File and a Master Password.

Key Generation: A unique 16-byte salt is generated via SecureRandom. The password and salt are fed into the PBKDF2 function to derive a secure 256-bit AES key.

Encryption: A 12-byte IV (Initialization Vector) is generated. The data is processed through the AES-GCM cipher engine.

Packaging: The final output is packaged with a custom binary header containing the Magic Bytes (ENCR), Version, Salt, IV, and the Tag-appended Ciphertext.

⚠️ Disclaimer
This utility is intended exclusively for educational purposes, defensive security study, and personal proof-of-work. Do not use this tool as the sole security layer for highly classified or production enterprise data without proper HSM (Hardware Security Module) integration.