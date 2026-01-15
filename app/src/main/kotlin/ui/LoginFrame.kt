package org.example.app

import javax.swing.*
import java.awt.*

class LoginFrame : JFrame("Login Sistem") {

    private val userField = JTextField()
    private val passField = JPasswordField()
    private val loginBtn = JButton("LOGIN")

    init {
        buildUI()
        isVisible = true
    }

    private fun buildUI() {
        size = Dimension(420, 300)
        defaultCloseOperation = EXIT_ON_CLOSE
        setLocationRelativeTo(null)
        layout = BorderLayout()

        val panel = JPanel(GridBagLayout())
        panel.background = Color.WHITE
        val gbc = GridBagConstraints()
        gbc.insets = Insets(8, 8, 8, 8)
        gbc.fill = GridBagConstraints.HORIZONTAL

        val title = JLabel("INVENTARIS BARANG")
        title.font = Font("Segoe UI", Font.BOLD, 22)
        title.horizontalAlignment = SwingConstants.CENTER
        title.foreground = Color(33, 150, 243)

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.gridwidth = 2
        panel.add(title, gbc)

        gbc.gridy++
        gbc.gridwidth = 1
        panel.add(JLabel("Username"), gbc)

        gbc.gridx = 1
        panel.add(userField, gbc)

        gbc.gridx = 0
        gbc.gridy++
        panel.add(JLabel("Password"), gbc)

        gbc.gridx = 1
        panel.add(passField, gbc)

        gbc.gridx = 0
        gbc.gridy++
        gbc.gridwidth = 2
        loginBtn.background = Color(33, 150, 243)
        loginBtn.foreground = Color.WHITE
        loginBtn.isFocusPainted = false
        panel.add(loginBtn, gbc)

        add(panel)

        loginBtn.addActionListener { doLogin() }
        rootPane.defaultButton = loginBtn
    }

    private fun doLogin() {
        val username = userField.text.trim()
        val password = String(passField.password)

        // ===== VALIDASI KOSONG =====
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!")
            passField.text = ""
            return
        }

        val regex = Regex("^[a-zA-Z0-9!@#\$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/]+$")

        if (!username.matches(regex) || !password.matches(regex)) {
            JOptionPane.showMessageDialog(
                this,
                "Username & password boleh berisi huruf, angka, dan simbol"
            )
            passField.text = ""
            return
        }

        if (username == "1" && password == "1") {
            JOptionPane.showMessageDialog(this, "Login berhasil")
            dispose()

            val main = MainFrame()
            main.extendedState = JFrame.MAXIMIZED_BOTH
            main.isVisible = true

        } else {
            JOptionPane.showMessageDialog(this, "Username atau password salah")
            passField.text = ""      // 🔥 AUTO KOSONG KALAU SALAH
            passField.requestFocus()
        }
    }
}
