package com.suat.kisiselfinans


import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private val dark = Color.rgb(18, 22, 32)
    private val panel = Color.rgb(31, 38, 52)
    private val accent = Color.rgb(70, 145, 255)
    private var income = 0.0
    private var expense = 0.0
    private val transactions = mutableListOf<String>()
    private lateinit var summary: TextView
    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
            setPadding(24, 24, 24, 16)
        }
        val title = text("SUAT KİŞİSEL FİNANS", 24, Color.WHITE, true)
        root.addView(title)
        root.addView(text("Kişisel gelir, gider ve borç kontrolü", 14, Color.LTGRAY, false))
        summary = text("", 18, Color.WHITE, true)
        val summaryCard = card().apply { addView(summary) }
        root.addView(summaryCard)

        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(button("+ Gelir", Color.rgb(30, 150, 100)) { addTransaction(true) }, weight())
        buttons.addView(button("− Gider", Color.rgb(210, 75, 75)) { addTransaction(false) }, weight())
        root.addView(buttons)

        root.addView(button("📅 Ödeme takvimi", accent) { simplePage("Ödeme Takvimi", "Yaklaşan ödemelerini burada takip edeceğiz.") })
        root.addView(button("💳 Kredi kartları", accent) { simplePage("Kredi Kartları", "Kart limitleri, borçlar ve son ödeme tarihleri.") })
        root.addView(button("🏦 Krediler", accent) { simplePage("Krediler", "Kredi taksitleri ve kalan borç takibi.") })
        root.addView(button("🎯 Finansal hedefler", accent) { simplePage("Finansal Hedefler", "Birikim hedeflerini oluştur ve ilerlemeni takip et.") })

        root.addView(text("Son işlemler", 18, Color.WHITE, true))
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(list) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        updateSummary()
    }


    private fun addTransaction(isIncome: Boolean) {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 12, 24, 12) }
        val amount = EditText(this).apply { hint = "Tutar (TL)"; inputType = 8194 }
        val note = EditText(this).apply { hint = if (isIncome) "Gelir açıklaması" else "Gider açıklaması" }
        layout.addView(amount); layout.addView(note)
        AlertDialog.Builder(this)
            .setTitle(if (isIncome) "Gelir ekle" else "Gider ekle")
            .setView(layout)
            .setNegativeButton("İptal", null)
            .setPositiveButton("Kaydet") { _, _ ->
                val value = amount.text.toString().replace(",", ".").toDoubleOrNull()
                if (value != null && value > 0) {
                    if (isIncome) income += value else expense += value
                    val label = (if (isIncome) "+" else "−") + " %.2f TL | %s".format(value, note.text.toString().ifBlank { if (isIncome) "Gelir" else "Gider" })
                    transactions.add(0, label)
                    updateSummary()
                } else Toast.makeText(this, "Geçerli bir tutar gir", Toast.LENGTH_SHORT).show()
            }.show()
    }


    private fun updateSummary() {
        summary.text = "Toplam gelir: %.2f TL\nToplam gider: %.2f TL\nNet bakiye: %.2f TL".format(income, expense, income - expense)
        list.removeAllViews()
        transactions.forEach { item ->
            val row = text(item, 15, Color.WHITE, false)
            row.setPadding(14, 14, 14, 14)
            list.addView(card().apply { addView(row) })
        }
    }

    private fun simplePage(pageTitle: String, description: String) {
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24); setBackgroundColor(dark) }
        page.addView(text(pageTitle, 24, Color.WHITE, true))
        page.addView(text(description, 16, Color.LTGRAY, false))
        page.addView(button("← Ana ekrana dön", accent) { showHome() })
        setContentView(page)
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(panel)
        setPadding(16, 16, 16, 16)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 12, 0, 12)
        layoutParams = lp
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(color)
        if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, 8, 0, 8)
    }

    private fun button(label: String, color: Int, action: () -> Unit): Button = Button(this).apply {
        text = label; setTextColor(Color.WHITE); setBackgroundColor(color); setOnClickListener { action() }
        val lp = LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 6, 0, 6); layoutParams = lp
    }
    private fun weight() = LinearLayout.LayoutParams(0, -2, 1f)
}
