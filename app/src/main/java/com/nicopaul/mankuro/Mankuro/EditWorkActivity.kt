package com.nicopaul.mankuro.Mankuro

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.nicopaul.mankuro.R
import com.nicopaul.mankuro.models.Work
import com.nicopaul.mankuro.utils.AccessibilityHelper

class EditWorkActivity : AppCompatActivity() {

    private var work: Work? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        AccessibilityHelper.applyAccessibility(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_work)

        val root = findViewById<View>(R.id.main)
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        work = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_WORK, Work::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_WORK) as? Work
        }

        val tvEditTitle = findViewById<TextView>(R.id.tvEditTitle)
        val etTitle = findViewById<TextInputEditText>(R.id.etEditTitle)
        val etType = findViewById<TextInputEditText>(R.id.etEditType)
        val etCurrentChapter = findViewById<TextInputEditText>(R.id.etCurrentChapter)
        val etTotalChapters = findViewById<TextInputEditText>(R.id.etTotalChapters)
        val etRating = findViewById<TextInputEditText>(R.id.etRating)
        val btnSave = findViewById<Button>(R.id.btnSaveWork)
        val btnDelete = findViewById<Button>(R.id.btnDeleteWork)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        if (work != null) {
            tvEditTitle.text = "Modificar Obra"
            etTitle.setText(work!!.title)
            etType.setText(work!!.type)
            etCurrentChapter.setText(work!!.currentChapter.toString())
            etTotalChapters.setText(work!!.totalChapters.toString())
            etRating.setText(work!!.rating.toString())
            btnDelete.visibility = View.VISIBLE
        } else {
            tvEditTitle.text = "Añadir Obra"
            etCurrentChapter.setText("0")
            etTotalChapters.setText("100")
            etRating.setText("8.0")
            btnDelete.visibility = View.GONE
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnSave.setOnClickListener {
            val title = etTitle.text?.toString()?.trim().orEmpty()
            val type = etType.text?.toString()?.trim().orEmpty()
            val currentChapterStr = etCurrentChapter.text?.toString()?.trim().orEmpty()
            val totalChaptersStr = etTotalChapters.text?.toString()?.trim().orEmpty()
            val ratingStr = etRating.text?.toString()?.trim().orEmpty()

            if (title.isEmpty()) {
                etTitle.error = "Introduce un título"
                return@setOnClickListener
            }

            val currentChapter = currentChapterStr.toIntOrNull() ?: 0
            val totalChapters = totalChaptersStr.toIntOrNull() ?: 100
            val rating = ratingStr.toDoubleOrNull() ?: 0.0

            val currentWork = work
            val resultWork = if (currentWork != null) {
                currentWork.copy(
                    title = title,
                    type = if (type.isEmpty()) "Manga" else type,
                    currentChapter = currentChapter,
                    totalChapters = totalChapters,
                    rating = rating
                )
            } else {
                Work(
                    id = System.currentTimeMillis().toInt(),
                    title = title,
                    type = if (type.isEmpty()) "Manga" else type,
                    currentChapter = currentChapter,
                    totalChapters = totalChapters,
                    rating = rating
                )
            }

            val resultIntent = Intent().apply {
                putExtra(EXTRA_WORK_RESULT, resultWork)
                putExtra(EXTRA_ACTION, ACTION_SAVE)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        btnDelete.setOnClickListener {
            val currentWork = work ?: return@setOnClickListener
            MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar obra")
                .setMessage("¿Estás seguro de que quieres eliminar \"${currentWork.title}\"?")
                .setPositiveButton("Eliminar") { _, _ ->
                    val resultIntent = Intent().apply {
                        putExtra(EXTRA_WORK_RESULT, currentWork)
                        putExtra(EXTRA_ACTION, ACTION_DELETE)
                    }
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    companion object {
        const val EXTRA_WORK = "extra_work"
        const val EXTRA_WORK_RESULT = "extra_work_result"
        const val EXTRA_ACTION = "extra_action"
        const val ACTION_SAVE = "action_save"
        const val ACTION_DELETE = "action_delete"
    }
}
