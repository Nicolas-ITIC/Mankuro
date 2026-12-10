package com.nicopaul.mankuro.MankuroFragments

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.nicopaul.mankuro.Mankuro.EditWorkActivity
import com.nicopaul.mankuro.MankuroViewModels.LibraryViewModel
import com.nicopaul.mankuro.R
import com.nicopaul.mankuro.adapters.LibraryAdapter
import com.nicopaul.mankuro.models.Work

class LibraryFragment : Fragment() {

    private lateinit var viewModel: LibraryViewModel
    private lateinit var adapter: LibraryAdapter

    private val editWorkLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val intent = result.data!!
            val action = intent.getStringExtra(EditWorkActivity.EXTRA_ACTION)
            val work = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getSerializableExtra(EditWorkActivity.EXTRA_WORK_RESULT, Work::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getSerializableExtra(EditWorkActivity.EXTRA_WORK_RESULT) as? Work
            }

            if (work != null) {
                if (action == EditWorkActivity.ACTION_DELETE) {
                    viewModel.deleteWork(work)
                } else {
                    val existingList = viewModel.works.value.orEmpty()
                    if (existingList.any { it.id == work.id }) {
                        viewModel.updateWork(work)
                    } else {
                        viewModel.addWork(work)
                    }
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.library_main_page, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[LibraryViewModel::class.java]

        val rvLibrary = view.findViewById<RecyclerView>(R.id.rvLibrary)
        rvLibrary.layoutManager = LinearLayoutManager(requireContext())

        adapter = LibraryAdapter(
            onItemClick = { work, _ ->
                openEditWorkScreen(work)
            },
            onItemLongClick = { work, _ ->
                showDeleteConfirmationDialog(work)
            }
        )
        rvLibrary.adapter = adapter

        viewModel.works.observe(viewLifecycleOwner) { workList ->
            adapter.submitList(workList)
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrEmpty()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                viewModel.clearMessageEvent()
            }
        }

        val btnAdd = view.findViewById<ImageView>(R.id.btnLibraryAdd)
        btnAdd?.setOnClickListener {
            openEditWorkScreen(null)
        }

        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fabAddWork)
        fabAdd?.setOnClickListener {
            openEditWorkScreen(null)
        }

        val btnFilters = view.findViewById<ImageView>(R.id.btnLibraryFilters)
        btnFilters?.setOnClickListener {
            Toast.makeText(requireContext(), "Filtros seleccionados", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openEditWorkScreen(work: Work?) {
        val intent = Intent(requireContext(), EditWorkActivity::class.java)
        if (work != null) {
            intent.putExtra(EditWorkActivity.EXTRA_WORK, work)
        }
        editWorkLauncher.launch(intent)
    }

    private fun showDeleteConfirmationDialog(work: Work) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar obra")
            .setMessage("¿Estás seguro de que deseas eliminar \"${work.title}\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteWork(work)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
