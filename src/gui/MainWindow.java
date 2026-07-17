package gui;

import crypto.CryptoUtils;
import service.FileEncryptionService;
import utility.InputValidator;
import exception.CryptoException;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Arrays;

public class MainWindow extends JFrame {

    // Theme Colors (Cybersecurity Dark Mode)
    private final Color BG_COLOR = new Color(24, 26, 31);
    private final Color PANEL_COLOR = new Color(33, 37, 43);
    private final Color TEXT_COLOR = new Color(171, 178, 191);
    private final Color ACCENT_COLOR = new Color(86, 182, 194); // Cyan
    private final Color SUCCESS_COLOR = new Color(152, 195, 121); // Green
    private final Color DANGER_COLOR = new Color(224, 108, 117); // Red
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font CODE_FONT = new Font("Consolas", Font.PLAIN, 14);

    private final JTextArea inputTextArea = new JTextArea(8, 40);
    private final JTextArea outputTextArea = new JTextArea(8, 40);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel statusBar = new JLabel(" System: Secured & Ready");
    private final JProgressBar operationProgressBar = new JProgressBar();
    
    private File chosenFile = null;
    private final JLabel chosenFileLabel = new JLabel("No target file picked.");

    public MainWindow() {
        super("Enterprise Cryptography Dashboard v2.0");
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(new Color(20, 22, 26));
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        JLabel titleLabel = new JLabel("🔒 ADVANCED ENCRYPTION ENGINE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(ACCENT_COLOR);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        JPanel rootContainer = new JPanel(new GridLayout(1, 2, 20, 0));
        rootContainer.setBorder(new EmptyBorder(20, 20, 20, 20));
        rootContainer.setBackground(BG_COLOR);

        // Left Workspace Block
        JPanel leftPanel = createStyledPanel("Standard Text Cipher Interface");

        JLabel passLabel = new JLabel("Authentication Master Key / Password:");
        passLabel.setForeground(TEXT_COLOR);
        passLabel.setFont(MAIN_FONT);
        leftPanel.add(passLabel);
        styleTextField(passwordField);
        leftPanel.add(passwordField);
        leftPanel.add(Box.createVerticalStrut(15));

        JLabel inputLabel = new JLabel("Plaintext Input View:");
        inputLabel.setForeground(TEXT_COLOR);
        inputLabel.setFont(MAIN_FONT);
        leftPanel.add(inputLabel);
        styleTextArea(inputTextArea);
        leftPanel.add(new JScrollPane(inputTextArea));
        leftPanel.add(Box.createVerticalStrut(15));

        JLabel outputLabel = new JLabel("Ciphertext Production Output:");
        outputLabel.setForeground(TEXT_COLOR);
        outputLabel.setFont(MAIN_FONT);
        leftPanel.add(outputLabel);
        styleTextArea(outputTextArea);
        outputTextArea.setEditable(false);
        outputTextArea.setForeground(SUCCESS_COLOR); // Output in green
        leftPanel.add(new JScrollPane(outputTextArea));
        leftPanel.add(Box.createVerticalStrut(15));

        JPanel textActionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        textActionRow.setBackground(PANEL_COLOR);
        
        JButton encryptTextBtn = createStyledButton("Encrypt Text", ACCENT_COLOR);
        JButton decryptTextBtn = createStyledButton("Decrypt Text", ACCENT_COLOR);
        JButton copyOutputBtn = createStyledButton("Copy Output", TEXT_COLOR);
        JButton clearTextBtn = createStyledButton("Reset Form", DANGER_COLOR);

        encryptTextBtn.addActionListener(e -> executeTextOperation(true));
        decryptTextBtn.addActionListener(e -> executeTextOperation(false));
        copyOutputBtn.addActionListener(e -> {
            if(!outputTextArea.getText().isEmpty()) {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(outputTextArea.getText()), null);
                updateStatus("String payload transferred to clipboard.", SUCCESS_COLOR);
            }
        });
        clearTextBtn.addActionListener(e -> {
            inputTextArea.setText("");
            outputTextArea.setText("");
            passwordField.setText("");
            updateStatus("Form views cleared.", TEXT_COLOR);
        });

        textActionRow.add(encryptTextBtn);
        textActionRow.add(decryptTextBtn);
        textActionRow.add(copyOutputBtn);
        textActionRow.add(clearTextBtn);
        leftPanel.add(textActionRow);

        // Right Workspace Block
        JPanel rightPanel = createStyledPanel("Secure Storage File Handler");

        JButton selectFileBtn = createStyledButton("Browse Local Storage Disk...", TEXT_COLOR);
        JButton encryptFileBtn = createStyledButton("Encrypt Target File", ACCENT_COLOR);
        JButton decryptFileBtn = createStyledButton("Decrypt Target File", ACCENT_COLOR);

        chosenFileLabel.setForeground(TEXT_COLOR);
        chosenFileLabel.setFont(MAIN_FONT);

        selectFileBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showOpenDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                chosenFile = fileChooser.getSelectedFile();
                chosenFileLabel.setText("Active file: " + chosenFile.getName());
                chosenFileLabel.setForeground(SUCCESS_COLOR);
                updateStatus("Target file pointer assigned.", TEXT_COLOR);
            }
        });

        encryptFileBtn.addActionListener(e -> executeFileOperation(true));
        decryptFileBtn.addActionListener(e -> executeFileOperation(false));

        rightPanel.add(selectFileBtn);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(chosenFileLabel);
        rightPanel.add(Box.createVerticalStrut(30));
        rightPanel.add(encryptFileBtn);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(decryptFileBtn);

        rootContainer.add(leftPanel);
        rootContainer.add(rightPanel);
        add(rootContainer, BorderLayout.CENTER);

        // Footer Monitoring Configuration Panel
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(new Color(20, 22, 26));
        bottomBar.setBorder(new EmptyBorder(8, 15, 8, 15));
        
        statusBar.setFont(CODE_FONT);
        statusBar.setForeground(SUCCESS_COLOR);
        bottomBar.add(statusBar, BorderLayout.WEST);
        
        operationProgressBar.setVisible(false);
        operationProgressBar.setForeground(ACCENT_COLOR);
        operationProgressBar.setBackground(BG_COLOR);
        bottomBar.add(operationProgressBar, BorderLayout.EAST);
        
        add(bottomBar, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    // UI Styling Helpers
    private JPanel createStyledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PANEL_COLOR);
        TitledBorder border = BorderFactory.createTitledBorder(new LineBorder(new Color(62, 68, 81), 1), title);
        border.setTitleColor(ACCENT_COLOR);
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.setBorder(new CompoundBorder(border, new EmptyBorder(15, 15, 15, 15)));
        return panel;
    }

    private void styleTextField(JTextField field) {
        field.setBackground(BG_COLOR);
        field.setForeground(Color.WHITE);
        field.setFont(CODE_FONT);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(62, 68, 81), 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
    }

    private void styleTextArea(JTextArea area) {
        area.setBackground(BG_COLOR);
        area.setForeground(Color.WHITE);
        area.setFont(CODE_FONT);
        area.setCaretColor(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 8, 8, 8));
    }

    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(62, 68, 81));
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(color, 1),
                new EmptyBorder(8, 15, 8, 15)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void updateStatus(String msg, Color color) {
        statusBar.setText(" > " + msg);
        statusBar.setForeground(color);
    }

    private void toggleUIProgressState(boolean isWorking) {
        operationProgressBar.setVisible(isWorking);
        operationProgressBar.setIndeterminate(isWorking);
    }

    // Execution Methods (Same Logic as before)
    private void executeTextOperation(boolean isEncrypt) {
        char[] pass = passwordField.getPassword();
        String textData = inputTextArea.getText();
        try {
            InputValidator.validatePassword(pass);
            InputValidator.validateText(textData, isEncrypt ? "Plaintext view area" : "Ciphertext view area");

            if (isEncrypt) {
                byte[] encryptedBytes = CryptoUtils.encrypt(textData.getBytes(StandardCharsets.UTF_8), pass);
                outputTextArea.setText(Base64.getEncoder().encodeToString(encryptedBytes));
                updateStatus("Success: AES-GCM 256-bit payload generated.", SUCCESS_COLOR);
            } else {
                byte[] rawPayload = Base64.getDecoder().decode(textData.trim());
                byte[] decryptedBytes = CryptoUtils.decrypt(rawPayload, pass);
                outputTextArea.setText(new String(decryptedBytes, StandardCharsets.UTF_8));
                updateStatus("Authentication payload recovery completed.", SUCCESS_COLOR);
            }
        } catch (IllegalArgumentException ex) {
            updateStatus("Error: Non-Base64 format content loaded.", DANGER_COLOR);
            JOptionPane.showMessageDialog(this, "The provided input text is not a valid Base64 encoded string.", "Format Failure", JOptionPane.ERROR_MESSAGE);
        } catch (CryptoException ex) {
            updateStatus("Cryptographic pipeline blocked.", DANGER_COLOR);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Security Alert", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(pass, '\0');
        }
    }

    private void executeFileOperation(boolean isEncrypt) {
        char[] pass = passwordField.getPassword();
        File target = chosenFile;

        try {
            InputValidator.validatePassword(pass);
            InputValidator.validateFile(target);

            toggleUIProgressState(true);
            updateStatus("Executing high-entropy asynchronous I/O stream...", ACCENT_COLOR);

            char[] threadPassCopy = Arrays.copyOf(pass, pass.length);

            SwingWorker<File, Void> worker = new SwingWorker<>() {
                @Override
                protected File doInBackground() throws Exception {
                    if (isEncrypt) return FileEncryptionService.encryptFile(target, threadPassCopy);
                    else return FileEncryptionService.decryptFile(target, threadPassCopy);
                }
                @Override
                protected void done() {
                    toggleUIProgressState(false);
                    Arrays.fill(threadPassCopy, '\0');
                    try {
                        File resultFile = get();
                        updateStatus("Process absolute complete: " + resultFile.getName(), SUCCESS_COLOR);
                        JOptionPane.showMessageDialog(MainWindow.this, "File operation successful!\nSaved at: " + resultFile.getName(), "Task Accomplished", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        updateStatus("Background operation failed.", DANGER_COLOR);
                        String errMsg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                        JOptionPane.showMessageDialog(MainWindow.this, errMsg, "System Processing Refusal", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();

        } catch (CryptoException ex) {
            updateStatus("File operation constraints violation.", DANGER_COLOR);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Issue", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(pass, '\0');
        }
    }
}