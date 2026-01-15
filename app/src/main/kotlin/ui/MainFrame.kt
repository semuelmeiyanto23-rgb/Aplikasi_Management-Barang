package org.example.app

import javax.swing.*
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener
import javax.swing.table.DefaultTableCellRenderer
import javax.swing.table.DefaultTableModel
import java.awt.*
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class MainFrame : JFrame("📦 Manajemen Inventaris Barang") {

    // ===== DATABASE =====
    private val barangDao = BarangDao()
    private val items = mutableListOf<Barang>()
    private val bufferItems = mutableListOf<Barang>()
    private var editingItem: Barang? = null
    private var currentFilter: List<Barang>? = null

    // ===== FORMAT =====
    private val rupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }
    private val dateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")

    // ===== FORM =====
    private val idField = JTextField()
    private val nameField = JTextField()
    private val qtyField = JTextField()
    private val priceField = JTextField()
    private val typeBox = JComboBox(arrayOf("", "Elektronik", "ATK", "Perabotan", "Perkakas", "Lainnya"))
    private val warehouseBox = JComboBox(arrayOf("", "Gudang 1", "Gudang 2"))

    // ===== SEARCH =====
    private val searchId = JTextField()
    private val searchName = JTextField()
    private val searchType = JComboBox(arrayOf("", "Elektronik", "ATK", "Perabotan", "Perkakas", "Lainnya"))
    private val searchWarehouse = JComboBox(arrayOf("", "Gudang 1", "Gudang 2"))
    private val searchBtn = JButton("\uD83D\uDD0E  Cari")
    private val kembaliBtn = JButton("↩\uFE0F  Kembali")

    // ===== TABLE =====
    private val tableModel = object : DefaultTableModel(
        arrayOf("No", "ID Barang", "Nama Barang", "Jenis", "Gudang", "Stok", "Harga", "Status", "Terakhir Diubah"), 0
    ) {
        override fun isCellEditable(row: Int, column: Int) = false
    }
    private val table = JTable(tableModel)

    // ===== BUTTON =====
    private val addBtn = JButton("➕  Tambah")
    private val updateBtn = JButton("\uD83D\uDD04Perbarui")
    private val editBtn = JButton("✏\uFE0F  Edit")
    private val deleteBtn = JButton("\uD83D\uDDD1\uFE0F  Hapus")
    private val deleteAllBtn = JButton("❌  Hapus Semua")
    private val saveBtn = JButton("\uD83D\uDCBE  Simpan")

    init {
        loadFromDatabase()
        buildUI()
        lockTable()
        setColumnWidth()
        setupRowColor()
        refreshTable()
        setNormalMode()
        setupSearchValidation()
        isVisible = true
    }

    // ================= UI =================
    private fun buildUI() {
        size = Dimension(1300, 620)
        defaultCloseOperation = EXIT_ON_CLOSE
        setLocationRelativeTo(null)
        layout = BorderLayout(8, 8)

        // ===== FORM =====
        val form = JPanel(GridLayout(2, 7, 8, 8))
        form.border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        listOf("ID Barang", "Nama Barang", "Jenis", "Gudang", "Jumlah", "Harga", "").forEach {
            form.add(JLabel(it))
        }

        form.add(idField)
        form.add(nameField)
        form.add(typeBox)
        form.add(warehouseBox)
        form.add(qtyField)
        form.add(priceField)

        val formBtn = JPanel(GridLayout(1, 2, 8, 0))
        styleButton(addBtn, Color(46, 125, 50))
        styleButton(updateBtn, Color(21, 101, 192))
        formBtn.add(addBtn)
        formBtn.add(updateBtn)
        form.add(formBtn)

        // ===== SEARCH =====
        val search = JPanel(GridLayout(10, 2, 8, 8))
        search.border = BorderFactory.createTitledBorder("\uD83D\uDD0E Pencarian")

        search.add(JLabel("ID Barang"))
        search.add(searchId)
        search.add(JLabel("Nama Barang"))
        search.add(searchName)
        search.add(JLabel("Jenis"))
        search.add(searchType)
        search.add(JLabel("Gudang"))
        search.add(searchWarehouse)

        searchBtn.isEnabled = false
        styleButton(searchBtn, Color(97, 97, 97))
        search.add(JLabel(""))
        search.add(searchBtn)

        // ===== BOTTOM =====
        val bottom = JPanel(BorderLayout())
        val left = JPanel(FlowLayout(FlowLayout.LEFT))

        styleButton(editBtn, Color(69, 90, 100))
        styleButton(deleteBtn, Color(198, 40, 40))
        styleButton(deleteAllBtn, Color(183, 28, 28))
        styleButton(saveBtn, Color(33, 150, 243))

        left.add(editBtn)
        left.add(deleteBtn)
        left.add(deleteAllBtn)
        left.add(saveBtn)

        styleButton(kembaliBtn, Color(33, 150, 243))
        kembaliBtn.isVisible = false

        bottom.add(left, BorderLayout.WEST)
        bottom.add(kembaliBtn, BorderLayout.EAST)

        add(form, BorderLayout.NORTH)
        add(search, BorderLayout.WEST)
        add(JScrollPane(table), BorderLayout.CENTER)
        add(bottom, BorderLayout.SOUTH)

        // ===== EVENT =====
        addBtn.addActionListener { addItem() }
        updateBtn.addActionListener { updateItem() }
        editBtn.addActionListener { enterEditMode() }
        deleteBtn.addActionListener { deleteItem() }
        deleteAllBtn.addActionListener { deleteAll() }
        saveBtn.addActionListener { saveData() }
        searchBtn.addActionListener { applyFilter() }
        kembaliBtn.addActionListener {
            currentFilter = null
            refreshTable()
            kembaliBtn.isVisible = false
        }
    }

    // ================= DATABASE =================
    private fun loadFromDatabase() {
        items.clear()
        items.addAll(barangDao.findAll())
    }

    private fun addItem() {
        val id = idField.text.trim()
        if (items.any { it.id == id } || bufferItems.any { it.id == id }) {
            JOptionPane.showMessageDialog(this, "ID sudah dipakai")
            return
        }

        val qty = qtyField.text.toIntOrNull()
        val price = priceField.text.toDoubleOrNull()

        if (id.isEmpty() || nameField.text.isEmpty() || qty == null || price == null ||
            typeBox.selectedIndex == 0 || warehouseBox.selectedIndex == 0) {
            JOptionPane.showMessageDialog(this, "Input tidak valid")
            return
        }

        bufferItems.add(
            Barang(id, nameField.text, typeBox.selectedItem.toString(),
                qty, price, warehouseBox.selectedItem.toString())
        )

        refreshTable()
        clearForm()
    }

    private fun saveData() {
        bufferItems.forEach { barangDao.insert(it) }
        bufferItems.clear()
        loadFromDatabase()
        refreshTable()
        JOptionPane.showMessageDialog(this, "Data berhasil disimpan")
    }

    private fun enterEditMode() {
        val row = table.selectedRow
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data dulu")
            return
        }

        val id = tableModel.getValueAt(row, 1).toString()

        editingItem = (items + bufferItems).firstOrNull { it.id == id }

        if (editingItem == null) {
            JOptionPane.showMessageDialog(this, "Data tidak ditemukan")
            return
        }

        val it = editingItem!!
        idField.text = it.id
        nameField.text = it.nama
        qtyField.text = it.jumlah.toString()
        priceField.text = it.harga.toString()
        typeBox.selectedItem = it.jenis
        warehouseBox.selectedItem = it.gudang

        idField.isEnabled = false
        addBtn.isEnabled = false
        updateBtn.isEnabled = true
    }

    private fun updateItem() {
        val item = editingItem ?: return
        item.nama = nameField.text
        item.jumlah = qtyField.text.toInt()
        item.harga = priceField.text.toDouble()
        item.jenis = typeBox.selectedItem.toString()
        item.gudang = warehouseBox.selectedItem.toString()
        item.lastUpdated = LocalDateTime.now()

        barangDao.update(item)
        loadFromDatabase()
        refreshTable()
        setNormalMode()
    }

    private fun deleteItem() {
        val row = table.selectedRow
        if (row == -1) return

        val id = tableModel.getValueAt(row, 1).toString()

        if (JOptionPane.showConfirmDialog(
                this,
                "Hapus data?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
            ) != JOptionPane.YES_OPTION
        ) return

        // 🔴 CEK BUFFER (BELUM SAVE)
        val bufferItem = bufferItems.find { it.id == id }
        if (bufferItem != null) {
            bufferItems.remove(bufferItem)
            refreshTable()
            return
        }

        // 🔵 JIKA SUDAH DI DATABASE
        barangDao.delete(id)
        loadFromDatabase()
        refreshTable()
    }

    private fun deleteAll() {
        if (JOptionPane.showConfirmDialog(
                this,
                "Hapus semua data?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
            ) != JOptionPane.YES_OPTION
        ) return

        bufferItems.clear()        //
        barangDao.deleteAll()      //
        loadFromDatabase()
        refreshTable()
    }

    // ================= TABLE =================
    private fun refreshTable() {
        tableModel.rowCount = 0
        val list = currentFilter ?: (items + bufferItems)
        var no = 1

        for (i in list) {
            val status = when {
                i.jumlah >= 10 -> "Stok Tersedia"
                i.jumlah in 5..9 -> "Stok Menipis"
                i.jumlah in 1..4 -> "Stok Hampir Habis"
                else -> "Stok Habis"
            }

            tableModel.addRow(arrayOf(
                no++, i.id, i.nama, i.jenis, i.gudang,
                i.jumlah, rupiah.format(i.harga), status,
                i.lastUpdated.format(dateFmt)
            ))
        }
    }

    // ===== LOCK TABLE =====
    private fun lockTable() {
        table.tableHeader.reorderingAllowed = false
        table.tableHeader.resizingAllowed = false
        table.autoResizeMode = JTable.AUTO_RESIZE_OFF
    }

    // ===== SET WIDTH (FITUR BARU) =====
    private fun setColumnWidth() {
        val widths = intArrayOf(80, 120, 240, 175, 180, 135, 180, 180, 140)
        for (i in widths.indices) {
            table.columnModel.getColumn(i).preferredWidth = widths[i]
        }
    }

    private fun setupRowColor() {
        val renderer = object : DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(
                table: JTable, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, column: Int
            ): Component {
                val c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column)
                val qty = table.model.getValueAt(row, 5).toString().toInt()
                if (!isSelected) {
                    c.foreground = when {
                        qty >= 10 -> Color(0, 128, 0)
                        qty in 5..9 -> Color(255, 165, 0)
                        qty in 1..4 -> Color.RED
                        else -> Color.BLACK
                    }
                }
                return c
            }
        }
        for (i in 0 until table.columnCount) {
            table.columnModel.getColumn(i).cellRenderer = renderer
        }
    }

    // ================= SEARCH =================
    private fun setupSearchValidation() {
        val listener = object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent?) = validateSearch()
            override fun removeUpdate(e: DocumentEvent?) = validateSearch()
            override fun changedUpdate(e: DocumentEvent?) = validateSearch()
        }
        searchId.document.addDocumentListener(listener)
        searchName.document.addDocumentListener(listener)
        searchType.addActionListener { validateSearch() }
        searchWarehouse.addActionListener { validateSearch() }
    }

    private fun validateSearch() {
        searchBtn.isEnabled =
            searchId.text.isNotBlank() ||
                    searchName.text.isNotBlank() ||
                    searchType.selectedIndex != 0 ||
                    searchWarehouse.selectedIndex != 0
    }

    private fun applyFilter() {
        currentFilter = items.filter {
            (searchId.text.isBlank() || it.id.contains(searchId.text, true)) &&
                    (searchName.text.isBlank() || it.nama.contains(searchName.text, true)) &&
                    (searchType.selectedIndex == 0 || it.jenis == searchType.selectedItem) &&
                    (searchWarehouse.selectedIndex == 0 || it.gudang == searchWarehouse.selectedItem)
        }

        if (currentFilter!!.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data tidak ditemukan")
            currentFilter = null
        }

        refreshTable()
        kembaliBtn.isVisible = currentFilter != null
    }

    private fun setNormalMode() {
        editingItem = null
        idField.isEnabled = true
        addBtn.isEnabled = true
        updateBtn.isEnabled = false
        clearForm()
    }

    private fun clearForm() {
        idField.text = ""
        nameField.text = ""
        qtyField.text = ""
        priceField.text = ""
        typeBox.selectedIndex = 0
        warehouseBox.selectedIndex = 0
    }

    private fun styleButton(btn: JButton, color: Color) {
        btn.background = color
        btn.foreground = Color.WHITE
        btn.isFocusPainted = false
    }
}
