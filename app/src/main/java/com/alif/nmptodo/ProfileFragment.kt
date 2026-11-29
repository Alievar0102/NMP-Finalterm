package com.alif.nmptodo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.squareup.picasso.Picasso
import com.alif.nmptodo.databinding.FragmentProfileBinding
import org.json.JSONObject

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding

    // Batas XP minimal tiap rank. Urutan index sama dengan rankLetters.
    private val rankLetters = listOf("F", "E", "D", "C", "B", "A", "S")
    private val rankMinXp = listOf(0, 100, 300, 600, 1000, 1500, 2100)
    private val rankTitles = listOf(
        "Rekrut Baru", "Petualang", "Pemburu Quest", "Veteran Guild",
        "Elite Guild", "Pahlawan Negeri", "Legenda Hidup"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Gambar pilihan skin cukup dimuat sekali di sini
        Picasso.get().load(Api.BASE_URL + "images/skin1.png").into(binding.imgSkin1)
        Picasso.get().load(Api.BASE_URL + "images/skin2.png").into(binding.imgSkin2)

        binding.imgSkin1.setOnClickListener { changeSkin(1) }
        binding.imgSkin2.setOnClickListener { changeSkin(2) }
        binding.btnLogout.setOnClickListener { logout() }
    }

    // Dipanggil tiap fragment tampil lagi, jadi XP/gold/penalty selalu terbaru
    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    // iduser dikirim LoginActivity lewat Intent dan disimpan di MainActivity
    private fun getIdUser(): Int {
        return (requireActivity() as MainActivity).iduser
    }

    private fun loadProfile() {
        val q = Volley.newRequestQueue(requireContext())
        val url = Api.BASE_URL + "getProfile.php"
        val iduser = getIdUser()

        val stringRequest = object : StringRequest(Request.Method.POST, url,
            Response.Listener {
                Log.d("profile", it)
                // Fragment bisa saja sudah ditutup sebelum respons datang
                if (isAdded) {
                    val obj = JSONObject(it)
                    if (obj.getString("result") == "SUCCESS") {
                        showProfile(obj.getJSONObject("data"))
                    }
                }
            },
            Response.ErrorListener {
                Log.e("profile", it.message.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["iduser"] = iduser.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun showProfile(data: JSONObject) {
        val username = data.getString("username")
        val rank = data.getString("rank").uppercase()
        val xp = data.getInt("xp")
        val gold = data.getInt("gold")
        val job = data.getString("job")
        val skin = data.getInt("skin")
        val penalty = data.getInt("penalty")

        with(binding) {
            txtUsername.text = username
            txtJob.text = getString(R.string.profile_job, job)
            txtXp.text = getString(R.string.profile_xp, xp)
            txtGold.text = getString(R.string.profile_gold, gold)
            txtRank.text = rank
        }

        showRankProgress(rank, xp)
        showSkin(skin)

        // getProfile.php hanya mengirim penalty > 0 pada panggilan yang menerapkannya.
        // Refresh berikutnya mengirim 0, jadi pesan tidak disembunyikan lagi.
        if (penalty > 0) {
            binding.txtPenalty.text = getString(R.string.profile_penalty, penalty)
            binding.txtPenalty.visibility = View.VISIBLE
        }
    }

    private fun showRankProgress(rank: String, xp: Int) {
        val idx = rankLetters.indexOf(rank).coerceAtLeast(0)
        binding.txtRankTitle.text = rankTitles[idx]

        if (idx == rankLetters.lastIndex) {
            // Rank S: bar penuh
            binding.progressRank.max = 100
            binding.progressRank.progress = 100
            binding.txtProgressLabel.text = getString(R.string.profile_progress_label_max)
            binding.txtProgressDetail.text = getString(R.string.profile_progress_detail_max, xp)
        } else {
            val current = rankMinXp[idx]
            val next = rankMinXp[idx + 1]
            // max harus di-set sebelum progress
            binding.progressRank.max = next - current
            binding.progressRank.progress = (xp - current).coerceIn(0, next - current)
            binding.txtProgressLabel.text =
                getString(R.string.profile_progress_label, rankLetters[idx + 1])
            binding.txtProgressDetail.text =
                getString(R.string.profile_progress_detail, xp, next, (next - xp).coerceAtLeast(0))
        }
    }

    private fun showSkin(skin: Int) {
        Picasso.get().load(Api.BASE_URL + "images/skin" + skin + ".png")
            .into(binding.imgCharacter)

        // Beri garis tepi pada skin yang sedang dipakai
        binding.cardSkin1.strokeWidth = if (skin == 1) 6 else 0
        binding.cardSkin2.strokeWidth = if (skin == 2) 6 else 0
    }

    private fun changeSkin(skin: Int) {
        val q = Volley.newRequestQueue(requireContext())
        val url = Api.BASE_URL + "updateProfile.php"
        val iduser = getIdUser()

        val stringRequest = object : StringRequest(Request.Method.POST, url,
            Response.Listener {
                Log.d("updateprofile", it)
                // Refresh profil supaya tampilan sama dengan data di server
                if (isAdded) {
                    loadProfile()
                }
            },
            Response.ErrorListener {
                Log.e("updateprofile", it.message.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["iduser"] = iduser.toString()
                // TODO: cocokkan nama parameter ini dengan updateProfile.php (punya A)
                params["skin"] = skin.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun logout() {
        // iduser hanya dibawa lewat Intent (belum ada SharedPreferences),
        // jadi cukup menutup MainActivity dan kembali ke layar login.
        startActivity(Intent(requireActivity(), LoginActivity::class.java))
        requireActivity().finish()
    }
}
