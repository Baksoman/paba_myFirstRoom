package com.paba.paba_myfirstroom

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.paba.paba_myfirstroom.database.Note
import com.paba.paba_myfirstroom.database.NoteRoomDatabase
import com.paba.paba_myfirstroom.databinding.ActivityTambahDataBinding
import com.paba.paba_myfirstroom.helper.DateHelper.getCurrentDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TambahData : AppCompatActivity() {
    private lateinit var binding: ActivityTambahDataBinding
    val DB = NoteRoomDatabase.getDatabase(this)
    var tanggal: String = getCurrentDate()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnTambah.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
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
    }
}