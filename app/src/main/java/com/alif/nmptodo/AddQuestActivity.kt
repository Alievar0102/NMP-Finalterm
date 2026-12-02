package com.alif.nmptodo

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.alif.nmptodo.databinding.ActivityAddQuestBinding
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.snackbar.Snackbar
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.HashMap

class AddQuestActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddQuestBinding

    private var selectedDeadline = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddQuestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pilihan diff awal
        binding.radioGrupDiff.check(R.id.radioEasy)

        // Pengaturan Seekbar
        binding.seekRepeat.max = 6
        binding.seekRepeat.progress = 0

        // Sembunyikan Pengulangan
        binding.txtRepeat.visibility = View.GONE
        binding.seekRepeat.visibility = View.GONE

        // Btn pilih tgl
        binding.btnDeadline.setOnClickListener {
            showDatePicker()
        }

        // Quest Berulang
        binding.switchBerulang.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.txtRepeat.visibility = View.VISIBLE
                binding.seekRepeat.visibility = View.VISIBLE
            } else {
                binding.txtRepeat.visibility = View.GONE
                binding.seekRepeat.visibility = View.GONE
            }
        }

        // Pengaturan Perulangan Hari
        binding.seekRepeat.setOnSeekBarChangeListener(
            object : android.widget.SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: android.widget.SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    val days = progress + 1

                    binding.txtRepeat.text =
                        "Ulangi setiap $days hari"
                }

                override fun onStartTrackingTouch(
                    seekBar: android.widget.SeekBar?
                ) {
                }

                override fun onStopTrackingTouch(
                    seekBar: android.widget.SeekBar?
                ) {
                }
            }
        )

        binding.btnTambah.setOnClickListener {
            submitQuest()
        }
        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    // Menampilkan DatePicker
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(year, month, day)
                selectedDeadline = SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.US
                ).format(calendar.time)

                val displayDate = SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale("id", "ID")
                ).format(calendar.time)
                binding.btnDeadline.text = displayDate
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.datePicker.minDate = System.currentTimeMillis() - 1000
        datePicker.show()
    }

    // Mengirim data quest
    private fun submitQuest() {
        val name = binding.txtNamaQuest.text.toString().trim()
        val detail = binding.txtDetailQuest.text.toString().trim()

        // Validasi nama quest
        if (name.isEmpty()) {
            binding.layoutNamaQuest.error =
                "Nama quest harus diisi"
            return
        } else {
            binding.layoutNamaQuest.error = null
        }

        // Validasi deadline
        if (selectedDeadline.isEmpty()) {
            Snackbar.make(
                binding.root,
                "Silakan pilih deadline terlebih dahulu",
                Snackbar.LENGTH_LONG
            ).show()
            return
        }

        // Mengambil difficulty
        val difficulty = when (
            binding.radioGrupDiff.checkedRadioButtonId
        ) {
            R.id.radioNormal -> "normal"
            R.id.radioHard -> "hard"
            else -> "easy"
        }

        // Mengambil pengaturan pengulangan
        val recurring = if (binding.switchBerulang.isChecked) 1 else 0

        val repeater = if (recurring == 1) {
            binding.seekRepeat.progress + 1
        } else {
            0
        }

        // Mengambil ID user dari Intent
        val iduser = intent.getIntExtra("iduser", 0)

        if (iduser <= 0) {
            Snackbar.make(
                binding.root,
                "ID pengguna tidak ditemukan",
                Snackbar.LENGTH_LONG
            ).show()
            return
        }

        // Mengirim data ke server
        addQuest(
            iduser,
            name,
            difficulty,
            detail,
            selectedDeadline,
            recurring,
            repeater
        )
    }
    private fun addQuest(
        iduser: Int,
        name: String,
        difficulty: String,
        detail: String,
        deadline: String,
        recurring: Int,
        repeater: Int
    ) {

        val request = object : StringRequest(
            Request.Method.POST,
            Api.BASE_URL + "addQuest.php",
            Response.Listener { response ->

                try {
                    val json = JSONObject(response)
                    if (json.optString("result") == "SUCCESS") {
                        Toast.makeText(
                            this,
                            "Quest berhasil ditambahkan",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()

                    } else {
                        val message = json.optString(
                            "message",
                            "Quest gagal ditambahkan"
                        )

                        Snackbar.make(
                            binding.root,
                            message,
                            Snackbar.LENGTH_LONG
                        ).show()
                    }

                } catch (e: Exception) {
                    Snackbar.make(
                        binding.root,
                        "Terjadi kesalahan membaca respons server",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            },

            Response.ErrorListener {
                Snackbar.make(
                    binding.root,
                    "Gagal terhubung ke server",
                    Snackbar.LENGTH_LONG
                ).show()
            }

        ) {

            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["iduser"] = iduser.toString()
                params["name"] = name
                params["difficulty"] = difficulty
                params["detail"] = detail
                params["deadline"] = deadline
                params["recurring"] = recurring.toString()
                params["repeater"] = repeater.toString()
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

}
