package com.paba.paba_myfirstroom

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.paba.paba_myfirstroom.database.Note
import com.paba.paba_myfirstroom.database.NoteRoomDatabase
import com.paba.paba_myfirstroom.databinding.ActivityTambahDataBinding
import com.paba.paba_myfirstroom.helper.DateHelper.getCurrentDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class TambahData : AppCompatActivity() {
    private lateinit var binding: ActivityTambahDataBinding
    val DB = NoteRoomDatabase.getDatabase(this)
    var tanggal: String = getCurrentDate()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        var iID: Int = 0
        var iAddEdit: Int = 0

        iID = intent.getIntExtra("noteId", 0)
        iAddEdit = intent.getIntExtra("addEdit", 0)

        if (iAddEdit == 0) {
            binding.btnTambah.visibility = View.VISIBLE
            binding.btnUpdate.visibility = View.GONE
            binding.etJudul.isEnabled = true
        } else {
            binding.btnTambah.visibility = View.GONE
            binding.btnUpdate.visibility = View.VISIBLE
            binding.etJudul.isEnabled = false

            CoroutineScope(Dispatchers.IO).async {
                val noteItem: Note = DB.noteDao().getNote(iID)
                withContext(Dispatchers.Main) {
                    binding.etJudul.setText(noteItem.judul)
                    binding.etDeskripsi.setText(noteItem.deskripsi)
                }
            }
        }

        binding.btnTambah.setOnClickListener {
            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().insert(
                    Note(
                        judul = binding.etJudul.text.toString(),
                        deskripsi = binding.etDeskripsi.text.toString(),
                        tanggal = tanggal
                    )
                )
                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }

        binding.btnUpdate.setOnClickListener {
            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().update(
                    isi_judul = binding.etJudul.text.toString(),
                    isi_deskripsi = binding.etDeskripsi.text.toString(),
                    isi_id = iID
                )
                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }
}