package com.paba.paba_myfirstroom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.paba.paba_myfirstroom.database.Note
import com.paba.paba_myfirstroom.database.NoteRoomDatabase
import com.paba.paba_myfirstroom.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var DB: NoteRoomDatabase
    private lateinit var binding: ActivityMainBinding

    private lateinit var adapterN: adapterNote
    private var arNote: MutableList<Note> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        adapterN = adapterNote(arNote)

        DB = NoteRoomDatabase.getDatabase(this)

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, TambahData::class.java))
        }

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapterN

        adapterN.setonItemClickCallBack(
            object : adapterNote.OnItemClickCallback {
                override fun delData(note: Note) {
                    CoroutineScope(Dispatchers.IO).async {
                        DB.noteDao().delete(note)
                        val note = DB.noteDao().selectAll()
                        Log.d("data ROOM", note.toString())

                        withContext(Dispatchers.Main) {
                            adapterN.isiData(note)
                        }
                    }
                }
            }
        )

        binding.etSearch.doOnTextChanged { text, start, before, count ->
            val filter = text?.toString().orEmpty().trim()
            val hasilFilter = if (filter.isEmpty()) {
                arNote
            } else {
                arNote.filter { item ->
                    item.judul.orEmpty().contains(
                        other = filter,
                        ignoreCase = true
                    ) ||
                            item.deskripsi.orEmpty().contains(
                                other = filter,
                                ignoreCase = true
                            )
                }
            }
            adapterN.isiData(hasilFilter)
        }
    }

    override fun onStart() {
        super.onStart()
        CoroutineScope(Dispatchers.Main).async {
            arNote = DB.noteDao().selectAll()
            Log.d("data ROOM", arNote.toString())
            adapterN.isiData(arNote)
        }
    }
}